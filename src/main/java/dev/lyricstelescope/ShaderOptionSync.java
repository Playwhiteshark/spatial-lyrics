package dev.lyricstelescope;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Sync only Iris's per-pack options files (PACK.zip.txt), NOT shaderpack ZIPs.
 * The active pack is source-of-truth at each explicit mode switch:
 * original -> managed before enabling; managed -> original on restore.
 *
 * To avoid silently overwriting independent original changes made while the
 * managed pack is active, restore checks the fingerprint saved at enable time.
 */
public final class ShaderOptionSync {
    private ShaderOptionSync() {}

    public static String fingerprint(Path file) throws IOException {
        if (Files.isSymbolicLink(file)) throw new IOException("Refusing linked shader options file");
        if (!Files.exists(file)) return "missing";
        if (!Files.isRegularFile(file) || Files.size(file)>8L*1024*1024)
            throw new IOException("Shader options file not a small regular file");
        try {
            MessageDigest md=MessageDigest.getInstance("SHA-256");
            try(InputStream in=Files.newInputStream(file)){
                byte[] chunk=new byte[8192];
                int n;
                while((n=in.read(chunk))!=-1) md.update(chunk,0,n);
            }
            return HexFormat.of().formatHex(md.digest());
        } catch(NoSuchAlgorithmException e) {
            throw new IOException("SHA-256 unavailable",e);
        }
    }

    /**
     * Copy changed options to the inactive pack. Always atomically replace
     * only .txt (never any .zip), backing up existing target to the supplied
     * private backup directory. If source has no settings, leave target alone
     * to avoid destroying old preferences.
     */
    public static void copy(Path source,Path target,Path backupDir,String expectedTarget) throws IOException{
        if (!source.getFileName().toString().endsWith(".zip.txt")
            || !target.getFileName().toString().endsWith(".zip.txt"))
            throw new IOException("Only Iris ZIP settings sidecars are supported");
        if (source.equals(target)) return;
        String before=fingerprint(target);
        if (expectedTarget!=null && !expectedTarget.equals(before))
            throw new IOException("Original shader settings changed separately; refusing to overwrite them");
        String from=fingerprint(source);
        if(from.equals(before))return;
        Files.createDirectories(backupDir);
        if (!before.equals("missing")) {
            Path backup=backupDir.resolve(target.getFileName()+"."+before.substring(0,16)+".bak");
            if(!Files.exists(backup)) Files.copy(target,backup);
        }
        // A missing Iris sidecar denotes default settings. Remove stale managed
        // options only after they have been backed up (above).
        if (from.equals("missing")) {
            Files.deleteIfExists(target);
            return;
        }
        Files.createDirectories(target.getParent());
        Path tmp=Files.createTempFile(target.getParent(),".spatial-lyrics-options-",".tmp");
        try{
            Files.copy(source,tmp,StandardCopyOption.REPLACE_EXISTING);
            try{
                Files.move(tmp,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            }catch(AtomicMoveNotSupportedException ignored){
                Files.move(tmp,target,StandardCopyOption.REPLACE_EXISTING);
            }
        }finally{ Files.deleteIfExists(tmp); }
    }
}
