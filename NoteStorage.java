import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public final class NoteStorage {
    private static final Path DATA_FILE = Path.of("notes.dat");
    private static final Path TEMP_FILE = Path.of("notes.dat.tmp");

    private NoteStorage() {
    }

    public static ArrayList<Note> load() throws IOException, ClassNotFoundException {
        if (!Files.exists(DATA_FILE)) {
            return new ArrayList<>();
        }

        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(DATA_FILE.toFile()))) {
            Object savedData = input.readObject();

            if (!(savedData instanceof ArrayList<?>)) {
                throw new IOException("The saved notebook data has an invalid format.");
            }

            ArrayList<Note> notes = new ArrayList<>();
            for (Object item : (ArrayList<?>) savedData) {
                if (!(item instanceof Note)) {
                    throw new IOException("The saved notebook contains invalid data.");
                }
                notes.add((Note) item);
            }
            return notes;
        }
    }

    public static void save(ArrayList<Note> notes) throws IOException {
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(TEMP_FILE.toFile()))) {
            output.writeObject(new ArrayList<>(notes));
        }

        try {
            Files.move(TEMP_FILE, DATA_FILE, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(TEMP_FILE, DATA_FILE, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
