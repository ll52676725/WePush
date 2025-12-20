import java.io.*;
import java.nio.charset.StandardCharsets;

public class RemoveBom {
    public static void main(String[] args) throws IOException {
        File dir = new File("src/main/java/com/fangxuele/tool/push/dao");
        File[] files = dir.listFiles(new FilenameFilter() {
            public boolean accept(File d, String name) {
                return name.endsWith(".java");
            }
        });
        
        for (File file : files) {
            System.out.println("Processing: " + file.getName());
            
            // Read file content
            byte[] content = java.nio.file.Files.readAllBytes(file.toPath());
            
            // Remove BOM if present
            if (content.length >= 3 && content[0] == (byte)0xEF && content[1] == (byte)0xBB && content[2] == (byte)0xBF) {
                byte[] newContent = new byte[content.length - 3];
                System.arraycopy(content, 3, newContent, 0, newContent.length);
                java.nio.file.Files.write(file.toPath(), newContent);
                System.out.println("Removed BOM from: " + file.getName());
            }
        }
        
        System.out.println("Done!");
    }
}