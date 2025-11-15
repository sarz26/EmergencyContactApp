package app;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class FileManager {
    private static final String DATA_DIR = "data";
    private static final String CONTACTS_FILE = "emergency_contacts.csv";
    private static final String BACKUP_DIR = "backups";
    private static final String HEADER = "Name,Phone,Email,Address,Category,Notes,DateAdded,IsEmergency";

    private final Path dataPath = Paths.get(DATA_DIR);
    private final Path contactsPath = dataPath.resolve(CONTACTS_FILE);
    private final Path backupsPath = dataPath.resolve(BACKUP_DIR);

    public FileManager() {
        try {
            Files.createDirectories(dataPath);
            Files.createDirectories(backupsPath);
            if (Files.notExists(contactsPath)) {
                Files.write(contactsPath, (HEADER + System.lineSeparator()).getBytes());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean saveContacts(List<Contact> contacts) {
        try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(contactsPath))) {
            out.println(HEADER);
            for (Contact c : contacts) if (c.isValid()) out.println(c.toCSV());
            return true;
        } catch (IOException e) { e.printStackTrace(); return false; }
    }

    public List<Contact> loadContacts() {
        List<Contact> list = new ArrayList<>();
        try (BufferedReader br = Files.newBufferedReader(contactsPath)) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                Contact c = Contact.fromCSV(line);
                if (c != null && c.isValid()) list.add(c);
            }
        } catch (IOException e) { e.printStackTrace(); }
        return list;
    }

    public boolean createBackup() {
        try {
            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));
            Path dst = backupsPath.resolve("contacts_backup_" + ts + ".csv");
            Files.copy(contactsPath, dst, StandardCopyOption.REPLACE_EXISTING);
            cleanupOldBackups(10);
            return true;
        } catch (IOException e) { e.printStackTrace(); return false; }
    }

    private void cleanupOldBackups(int keep) {
        try {
            List<Path> files = new ArrayList<>();
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(backupsPath, "*.csv")) {
                for (Path p : ds) files.add(p);
            }
            files.sort((a,b) -> {
                try {
                    return Files.getLastModifiedTime(b).compareTo(Files.getLastModifiedTime(a));
                } catch (IOException e) { return 0; }
            });
            for (int i = keep; i < files.size(); i++) Files.deleteIfExists(files.get(i));
        } catch (IOException ignored) {}
    }

    public boolean exportContacts(List<Contact> contacts, String filePath) {
        try (PrintWriter out = new PrintWriter(new FileWriter(filePath))) {
            out.println(HEADER);
            for (Contact c : contacts) if (c.isValid()) out.println(c.toCSV());
            return true;
        } catch (IOException e) { e.printStackTrace(); return false; }
    }

    public List<Contact> importContacts(String filePath) {
        List<Contact> list = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                Contact c = Contact.fromCSV(line);
                if (c != null && c.isValid()) list.add(c);
            }
        } catch (IOException e) { e.printStackTrace(); }
        return list;
    }

    public String getContactsFilePath() { return contactsPath.toAbsolutePath().toString(); }
    public long getFileSize() {
        try { return Files.size(contactsPath); } catch (IOException e) { return 0L; }
    }
}
