"""Fix original @Mixin retention: CLASS / RuntimeInvisibleAnnotations.

The old v0.1.0 jar is compiled against incorrect local stubs with RUNTIME
retention for @Mixin. Mixin itself inspects ASM's invisibleAnnotations.
We modify only the mixin class's class-level annotation-attribute name index;
field @Shadow and method @Inject annotations remain runtime-visible.
"""
import struct

def u2(b, p): return struct.unpack_from('>H', b, p)[0]
def u4(b, p): return struct.unpack_from('>I', b, p)[0]
def put2(b, p, x): struct.pack_into('>H', b, p, x)

def parse_cp(data):
    cp_count = u2(data, 8)
    offset = 10
    labels = {}
    i = 1
    while i < cp_count:
        tag = data[offset]
        if tag == 1:
            length = u2(data, offset + 1)
            labels[i] = bytes(data[offset + 3:offset + 3 + length]).decode('utf8')
            offset += 3 + length
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18): offset += 5
        elif tag in (5, 6): offset += 9; i += 1
        elif tag in (7, 8, 16, 19, 20): offset += 3
        elif tag == 15: offset += 4
        else: raise ValueError(f'Unsupported classfile constant pool tag {tag} at {offset}')
        i += 1
    return cp_count, offset, labels

def skip_attrs(data, pos):
    count = u2(data, pos); pos += 2
    for _ in range(count):
        length = u4(data, pos + 2)
        pos += 6 + length
    return pos

def class_attributes_start(data, cp_end):
    p = cp_end + 6  # access, this, super
    p += 2 + 2 * u2(data, p)  # interface count and interfaces
    for _ in range(u2(data, p)):
        pass
    fields = u2(data, p); p += 2
    for _ in range(fields): p = skip_attrs(data, p + 6)
    methods = u2(data, p); p += 2
    for _ in range(methods): p = skip_attrs(data, p + 6)
    return p

def fix(data):
    data = bytearray(data)
    count, end, labels = parse_cp(data)
    p = class_attributes_start(data, end)
    class_count = u2(data, p); p += 2
    found = None
    for _ in range(class_count):
        attr_index = u2(data, p)
        length = u4(data, p + 2)
        if labels.get(attr_index) == 'RuntimeVisibleAnnotations':
            # The original mixin class has exactly one class annotation: @Mixin.
            content = bytes(data[p+6:p+6+length])
            assert b'org/spongepowered/asm/mixin/Mixin' not in content or u2(data, p + 6) >= 1
            found = p
        p += 6 + length
    if found is None: raise ValueError('Expected class-level RuntimeVisibleAnnotations was not found')
    label = b'RuntimeInvisibleAnnotations'
    assert count < 65535
    extra = b'\x01' + struct.pack('>H', len(label)) + label
    out = bytearray(data[:end] + extra + data[end:])
    put2(out, 8, count)
    put2(out, 8, count + 1)
    put2(out, found + len(extra), count)
    assert u2(out, found + len(extra)) == count
    return bytes(out)
