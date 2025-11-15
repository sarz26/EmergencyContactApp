package app;

import java.util.*;
import java.util.stream.Collectors;

public class ContactManager {
    private final List<Contact> contacts = new ArrayList<>();
    private final FileManager fileManager = new FileManager();
    private final List<ContactChangeListener> listeners = new ArrayList<>();

    public static final String[] CATEGORIES = { "Police","Fire","Medical","Family","Friend","Work","Others" };

    public ContactManager() { contacts.addAll(fileManager.loadContacts()); }

    public interface ContactChangeListener {
        void onContactsChanged();
        void onContactAdded(Contact contact);
        void onContactUpdated(Contact contact);
        void onContactDeleted(Contact contact);
    }

    public void addChangeListener(ContactChangeListener l) { listeners.add(l); }
    private void notifyAllChanged() { listeners.forEach(ContactChangeListener::onContactsChanged); }
    private void notifyAdded(Contact c) { listeners.forEach(l -> l.onContactAdded(c)); }
    private void notifyUpdated(Contact c) { listeners.forEach(l -> l.onContactUpdated(c)); }
    private void notifyDeleted(Contact c) { listeners.forEach(l -> l.onContactDeleted(c)); }

    public boolean addContact(Contact c) {
        if (c == null || !c.isValid()) return false;
        if (contacts.contains(c)) return false;
        contacts.add(c);
        fileManager.saveContacts(contacts);
        notifyAdded(c); notifyAllChanged();
        return true;
    }

    public boolean updateContact(Contact oldC, Contact newC) {
        if (oldC == null || newC == null || !newC.isValid()) return false;
        int idx = contacts.indexOf(oldC);
        if (idx < 0) return false;
        contacts.set(idx, newC);
        fileManager.saveContacts(contacts);
        notifyUpdated(newC); notifyAllChanged();
        return true;
    }

    public boolean deleteContact(Contact c) {
        if (c == null) return false;
        boolean removed = contacts.remove(c);
        if (removed) {
            fileManager.saveContacts(contacts);
            notifyDeleted(c); notifyAllChanged();
        }
        return removed;
    }

    public List<Contact> getAllContacts() { return new ArrayList<>(contacts); }
    public int getContactCount() { return contacts.size(); }

    public List<Contact> searchContactsByName(String q) {
        if (q == null || q.trim().isEmpty()) return getAllContacts();
        String s = q.toLowerCase();
        return contacts.stream().filter(c -> c.getName()!=null && c.getName().toLowerCase().contains(s)).collect(Collectors.toList());
    }

    public List<Contact> getEmergencyContacts() {
        return contacts.stream().filter(Contact::isEmergencyContact).collect(Collectors.toList());
    }

    public Map<String,Integer> getContactCountByCategory() {
        Map<String,Integer> map = new LinkedHashMap<>();
        for (String cat : CATEGORIES) map.put(cat, 0);
        for (Contact c : contacts) map.put(c.getCategory(), map.getOrDefault(c.getCategory(), 0)+1);
        return map;
    }

    public Contact getContact(String name, String phone) {
        for (Contact c : contacts)
            if (Objects.equals(c.getName(), name) && Objects.equals(c.getPhoneNumber(), phone)) return c;
        return null;
    }

    public void clearAllContacts() { contacts.clear(); fileManager.saveContacts(contacts); notifyAllChanged(); }

    public boolean createBackup() { return fileManager.createBackup(); }

    public boolean exportContacts(String path) { return fileManager.exportContacts(contacts, path); }

    public boolean importContacts(String path, boolean replace) {
        List<Contact> imp = fileManager.importContacts(path);
        if (imp.isEmpty()) return false;
        if (replace) { contacts.clear(); contacts.addAll(imp); }
        else {
            for (Contact c : imp) if (!contacts.contains(c)) contacts.add(c);
        }
        fileManager.saveContacts(contacts);
        notifyAllChanged();
        return true;
    }

    public String getDataFilePath() { return fileManager.getContactsFilePath(); }
    public long getDataFileSize() { return fileManager.getFileSize(); }
}
