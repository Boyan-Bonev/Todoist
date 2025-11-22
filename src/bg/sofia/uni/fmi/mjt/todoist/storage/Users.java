package bg.sofia.uni.fmi.mjt.todoist.storage;

import bg.sofia.uni.fmi.mjt.todoist.storage.fileusage.StorageFileUsage;
import bg.sofia.uni.fmi.mjt.todoist.user.User;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Users implements Storage<User, Map<String, User>> {

    private final Map<String, User> users;

    public Users() {
        users = new ConcurrentHashMap<>();
    }

    public Users(String filePath) throws IOException {
        Type mapType = new TypeToken<Map<String, User>>() { } .getType();
        users = StorageFileUsage.importMapFromFile(filePath, mapType);
    }

    @Override
    public boolean add(User data) {
        if (data == null) {
            throw new IllegalArgumentException("Cannot add a null user!");
        }
        if (!users.containsKey(data.getUsername())) {
            users.put(data.getUsername(), data);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public boolean remove(User data) {
        if (data != null && users.containsKey(data.getUsername())) {
            users.remove(data.getUsername());
            return true;
        } else {
            return false;
        }
    }

    @Override
    public Map<String, User> getFullData() {
        return users;
    }

    @Override
    public boolean contains(User data) {
        return data != null && users.containsKey(data.getUsername());
    }

    @Override
    public User find(User data) {
        return data == null ? null : users.get(data.getUsername());
    }
}
