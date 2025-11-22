package bg.sofia.uni.fmi.mjt.todoist.storage;

import bg.sofia.uni.fmi.mjt.todoist.collaboration.Collaboration;
import bg.sofia.uni.fmi.mjt.todoist.storage.fileusage.StorageFileUsage;
import bg.sofia.uni.fmi.mjt.todoist.user.User;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Collaborations implements
        Storage<Collaboration, Map<User, Map<String, Collaboration>>> {

    private final Map<User, Map<String, Collaboration>> collaborations;

    public Collaborations() {
        collaborations = new ConcurrentHashMap<>();
    }

    public Collaborations(String filePath) throws IOException {
        Type mapType = new TypeToken<ConcurrentHashMap
                <User, ConcurrentHashMap<String, Collaboration>>>() { }
                .getType();
        collaborations = StorageFileUsage.importMapFromFile(filePath, mapType);
    }

    @Override
    public boolean add(Collaboration data) {
        if (data == null) {
            throw new IllegalArgumentException(
                    "Cannot add a null collaboration!");
        }

        collaborations.putIfAbsent(
                data.getCreator(), new ConcurrentHashMap<>());

        return collaborations.get(data.getCreator())
                .putIfAbsent(data.getName(), data) == null;
    }

    @Override
    public boolean remove(Collaboration data) {
        return data != null
                && collaborations.containsKey(data.getCreator())
                && collaborations.get(data.getCreator())
                .remove(data.getName()) != null;
    }

    @Override
    public Map<User, Map<String, Collaboration>> getFullData() {
        return collaborations;
    }

    @Override
    public boolean contains(Collaboration data) {
        return data != null
                && collaborations.containsKey(data.getCreator())
                && collaborations.get(data.getCreator())
                .containsKey(data.getName());
    }

    @Override
    public Collaboration find(Collaboration data) {
        if (data != null && collaborations.containsKey(
                        data.getCreator())) {
            return collaborations.get(data.getCreator())
                    .get(data.getName());
        } else {
            return null;
        }
    }
}
