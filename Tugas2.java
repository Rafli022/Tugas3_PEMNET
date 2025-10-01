import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.util.zip.*;

public class Tugas2 {
    
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        File folderBackup = new File("backup");
        if (!folderBackup.exists()) {
            folderBackup.mkdir();
        }
        
        System.out.println("=== JAVA STREAM & ZIP ===");
        System.out.println("1. Backup Otomatis (Log Files)");
        System.out.println("2. Arsip Catatan (Text ke ZIP)"); 
        System.out.println("3. Ekstrak dengan Filter (.txt only)");
        System.out.print("Pilih (1-3): ");
        
        int pilihan = input.nextInt();
        input.nextLine();
        
        switch(pilihan) {
            case 1: backupOtomatis(); break;
            case 2: arsipCatatan(); break;
            case 3: ekstrakFilter(); break;
            default: System.out.println("Pilihan salah!");
        }
        
        input.close();
    }
    
    static void backupOtomatis() {
        System.out.println("\n--- BACKUP OTOMATIS ---");
        
        try {
           
            buatFileLog("Membuat file log awal untuk backup");

            FileOutputStream fos = new FileOutputStream("backup/backup.zip");
            BufferedOutputStream bos = new BufferedOutputStream(fos);
            ZipOutputStream zos = new ZipOutputStream(bos);
            
            File logFile = new File("backup/app.log");
            FileInputStream fis = new FileInputStream(logFile);
            BufferedInputStream bis = new BufferedInputStream(fis);
            
            ZipEntry entry = new ZipEntry("app.log");
            zos.putNextEntry(entry);
            
            byte[] buffer = new byte[1024];
            int panjang;
            while((panjang = bis.read(buffer)) > 0) {
                zos.write(buffer, 0, panjang);
            }
            
            bis.close();
            fis.close();
            zos.closeEntry();
            zos.close();
            bos.close();
            fos.close();
        
            System.out.println("✅ Backup berhasil: backup/backup.zip");
            buatFileLog("Backup berhasil dibuat ke backup/backup.zip");
            
        } catch(Exception e) {
            System.out.println("Error: " + e.getMessage());
            try { buatFileLog("Error saat backup: " + e.getMessage()); } catch(IOException ex) {}
        }
    }
    
    static void arsipCatatan() {
        System.out.println("\n--- ARSIP CATATAN MAHASISWA ---");
        Scanner input = new Scanner(System.in);
        
        try {
            System.out.print("Nama file catatan: ");
            String namaFile = "backup/" + input.nextLine() + ".txt";
            
            buatFileCatatan(namaFile);
            buatFileLog("Membuat file catatan: " + namaFile);
            
            FileOutputStream fos = new FileOutputStream(namaFile + ".zip");
            BufferedOutputStream bos = new BufferedOutputStream(fos);
            ZipOutputStream zos = new ZipOutputStream(bos);
            
            FileInputStream fis = new FileInputStream(namaFile);
            BufferedInputStream bis = new BufferedInputStream(fis);
            
            ZipEntry entry = new ZipEntry(new File(namaFile).getName());
            zos.putNextEntry(entry);
            
            byte[] buffer = new byte[1024];
            int panjang;
            while((panjang = bis.read(buffer)) > 0) {
                zos.write(buffer, 0, panjang);
            }
            
            bis.close();
            fis.close();
            zos.closeEntry();
            zos.close();
            bos.close();
            fos.close();
            
            System.out.println("✅ Catatan diarsipkan: " + namaFile + ".zip");
            buatFileLog("Catatan berhasil diarsipkan: " + namaFile + ".zip");
            
        } catch(Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            try { buatFileLog("Error saat arsip catatan: " + e.getMessage()); } catch(IOException ex) {}
        }
    }
    
    static void ekstrakFilter() {
        System.out.println("\n--- EKSTRAK FILTER (.txt only) ---");
        Scanner input = new Scanner(System.in);
        
        try {
            System.out.print("Nama file ZIP: ");
            String zipFile = input.nextLine();
            
            FileInputStream fis = new FileInputStream(zipFile);
            BufferedInputStream bis = new BufferedInputStream(fis);
            ZipInputStream zis = new ZipInputStream(bis);
            
            ZipEntry entry;
            int jumlahFile = 0;
            
            while((entry = zis.getNextEntry()) != null) {
                String namaFile = entry.getName();
                
                if(namaFile.endsWith(".txt")) {
                    FileOutputStream fos = new FileOutputStream("backup/" + namaFile);
                    BufferedOutputStream bos = new BufferedOutputStream(fos);
                    
                    byte[] buffer = new byte[1024];
                    int panjang;
                    while((panjang = zis.read(buffer)) > 0) {
                        bos.write(buffer, 0, panjang);
                    }
                    
                    bos.close();
                    fos.close();
                    
                    System.out.println("📄 Ekstrak: backup/" + namaFile);
                    buatFileLog("Ekstrak file .txt: " + namaFile);
                    jumlahFile++;
                } else {
                    System.out.println("⏭️  Skip: " + namaFile + " (bukan .txt)");
                    buatFileLog("Skip file non-txt: " + namaFile);
                }
                
                zis.closeEntry();
            }
            
            zis.close();
            bis.close();
            fis.close();
            
            System.out.println("✅ Selesai! File .txt yang diekstrak: " + jumlahFile);
            buatFileLog("Ekstraksi selesai. Total file .txt: " + jumlahFile);
            
        } catch(Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            try { buatFileLog("Error saat ekstraksi: " + e.getMessage()); } catch(IOException ex) {}
        }
    }
    
    static void buatFileLog(String pesan) throws IOException {
     
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String waktu = LocalDateTime.now().format(formatter);

        PrintWriter pw = new PrintWriter(new FileWriter("backup/app.log", true));
        pw.println(waktu + " - " + pesan);
        pw.close();
    }
    
    static void buatFileCatatan(String namaFile) throws IOException {
        PrintWriter pw = new PrintWriter(new FileWriter(namaFile));
        pw.println("=== CATATAN MAHASISWA ===");
        pw.println("Mata Kuliah: Pemrograman Internet");
        pw.println("");
        pw.println("Konsep Penting:");
        pw.println("1. FileInputStream/FileOutputStream");
        pw.println("2. BufferedInputStream/BufferedOutputStream"); 
        pw.println("3. ZipInputStream/ZipOutputStream");
        pw.println("4. Stream Layering untuk performa");
        pw.close();
    }
}
