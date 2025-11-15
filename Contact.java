package app;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Contact {
    private String name;
    private String phoneNumber;
    private String email;
    private String address;
    private String category;
    private String notes;
    private LocalDateTime dateAdded;
    private boolean emergencyContact;

    public Contact() {
        this.dateAdded = LocalDateTime.now();
        this.emergencyContact = true;
    }

    public Contact(String name, String phoneNumber, String email, String address, String category, String notes) {
        this.name = name;
        this.phoneNumber = normalizePhone(phoneNumber);
        this.email = email == null ? "" : email;
        this.address = address == null ? "" : address;
        this.category = category == null ? "Others" : category;
        this.notes = notes == null ? "" : notes;
        this.dateAdded = LocalDateTime.now();
        this.emergencyContact = true;
    }

    private String normalizePhone(String phone) {
        if (phone == null) return "";
        String cleaned = phone.replaceAll("[\\s\\-\\(\\)\\+]", "");
        if (cleaned.length() == 10 && cleaned.matches("\\d{10}")) return "+91" + cleaned;
        if (cleaned.length() == 12 && cleaned.startsWith("91")) return "+" + cleaned;
        return phone.trim();
    }

    public boolean isValid() {
        return name != null && !name.trim().isEmpty()
            && phoneNumber != null && !phoneNumber.trim().isEmpty();
    }

    public String toCSV() {
        DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("%s,%s,%s,%s,%s,%s,%s,%b",
                csv(name), csv(phoneNumber), csv(email),
                csv(address), csv(category), csv(notes),
                dateAdded.format(f), emergencyContact);
    }

    public static Contact fromCSV(String line) {
        if (line == null || line.trim().isEmpty()) return null;
        String[] fields = line.split(",", -1);
        if (fields.length < 8) return null;
        Contact c = new Contact();
        c.setName(fields[0]);
        c.setPhoneNumber(fields[1]);
        c.setEmail(fields[2]);
        c.setAddress(fields[3]);
        c.setCategory(fields[4]);
        c.setNotes(fields[5]);
        try {
            DateTimeFormatter f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            c.setDateAdded(LocalDateTime.parse(fields[6], f));
        } catch (Exception e) {
            c.setDateAdded(LocalDateTime.now());
        }
        c.setEmergencyContact(Boolean.parseBoolean(fields[7]));
        return c;
    }

    private String csv(String s) { return s == null ? "" : s.replace(",", ";"); }

    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail() { return email; }
    public String getAddress() { return address; }
    public String getCategory() { return category; }
    public String getNotes() { return notes; }
    public LocalDateTime getDateAdded() { return dateAdded; }
    public boolean isEmergencyContact() { return emergencyContact; }

    public void setName(String name) { this.name = name; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = normalizePhone(phoneNumber); }
    public void setEmail(String email) { this.email = email == null ? "" : email; }
    public void setAddress(String address) { this.address = address == null ? "" : address; }
    public void setCategory(String category) { this.category = category == null ? "Others" : category; }
    public void setNotes(String notes) { this.notes = notes == null ? "" : notes; }
    public void setDateAdded(LocalDateTime dateAdded) { this.dateAdded = dateAdded; }
    public void setEmergencyContact(boolean emergencyContact) { this.emergencyContact = emergencyContact; }

    @Override public String toString() { return String.format("%s (%s) - %s", name, category, phoneNumber); }
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Contact)) return false;
        Contact contact = (Contact) o;
        return Objects.equals(name, contact.name) && Objects.equals(phoneNumber, contact.phoneNumber);
    }
    @Override public int hashCode() { return Objects.hash(name, phoneNumber); }
}
