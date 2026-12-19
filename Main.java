import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

public class Main {
    private static final Scanner INPUT = new Scanner(System.in);
    private static final ArrayList<Note> NOTES = new ArrayList<>();
    private static final Set<String> RESERVED_NAMES = Set.of(
            "CON", "PRN", "AUX", "NUL",
            "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9",
            "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9"
    );
    private static boolean running = true;

    public static void main(String[] args) {
        try {
            NOTES.addAll(NoteStorage.load());
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Could not load the saved notes: " + e.getMessage());
            System.out.println("The program was stopped to protect the existing data.");
            return;
        }

        System.out.println("Personal Notebook");

        while (running) {
            showMainMenu();
            String choice = readLine("Choose an option: ");
            if (choice == null) {
                break;
            }

            switch (choice.trim()) {
                case "1":
                    addNote();
                    break;
                case "2":
                    removeNote();
                    break;
                case "3":
                    showNotes();
                    break;
                case "4":
                    exportNote();
                    break;
                case "0":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option. Please choose a number from 0 to 4.");
            }
        }

        System.out.println("Notebook closed.");
    }

    private static void showMainMenu() {
        System.out.println();
        System.out.println("1- Add");
        System.out.println("2- Remove");
        System.out.println("3- Notes");
        System.out.println("4- Export");
        System.out.println("0- Exit");
    }

    private static void addNote() {
        System.out.println();
        String titleInput = readLine("Please choose a title for the note (enter 0 to return): ");
        if (titleInput == null) {
            return;
        }

        String title = titleInput.trim();
        if (title.equals("0")) {
            return;
        }

        if (!isValidTitle(title)) {
            System.out.println("Invalid title. Use 1 to 80 characters and avoid file-system reserved characters or names.");
            return;
        }

        try {
            ensureUniqueTitle(title);
        } catch (DuplicateNoteException e) {
            System.out.println(e.getMessage());
            return;
        }

        System.out.println("Enter your note. Type # on a separate line to finish.");
        System.out.println("Type !cancel on a separate line to return without saving.");

        ArrayList<String> lines = new ArrayList<>();
        while (running) {
            String line = readLine("");
            if (line == null) {
                return;
            }
            if (line.equals("#")) {
                break;
            }
            if (line.equals("!cancel")) {
                System.out.println("Adding the note was canceled.");
                return;
            }
            lines.add(line);
        }

        if (!running) {
            return;
        }

        boolean hasContent = false;
        for (String line : lines) {
            if (!line.isBlank()) {
                hasContent = true;
                break;
            }
        }
        if (!hasContent) {
            System.out.println("The note was not saved because its content is empty.");
            return;
        }

        String content = String.join(System.lineSeparator(), lines);

        Note note = new Note(title, content, LocalDate.now());
        NOTES.add(note);
        try {
            NoteStorage.save(NOTES);
        } catch (IOException e) {
            NOTES.remove(note);
            System.out.println("The note could not be saved: " + e.getMessage());
            return;
        }
        System.out.println("The new note has been added successfully!");
    }

    private static void ensureUniqueTitle(String title) throws DuplicateNoteException {
        for (Note note : NOTES) {
            if (note.getTitle().equalsIgnoreCase(title)) {
                throw new DuplicateNoteException("A note with this title already exists.");
            }
        }
    }

    private static void removeNote() {
        System.out.println();
        if (NOTES.isEmpty()) {
            System.out.println("There are no notes to remove.");
            return;
        }

        printNotesList();
        while (running) {
            String choice = readLine("Choose a note to remove or enter '0' to return: ");
            if (choice == null || choice.trim().equals("0")) {
                return;
            }

            int index = parseIndex(choice, NOTES.size());
            if (index == -1) {
                System.out.println("Invalid selection. Please enter a number from 1 to " + NOTES.size() + ".");
                continue;
            }

            Note removed = NOTES.remove(index);
            try {
                NoteStorage.save(NOTES);
                System.out.println("The note has been removed successfully!");
            } catch (IOException e) {
                NOTES.add(index, removed);
                System.out.println("The note could not be removed because the changes could not be saved: " + e.getMessage());
            }
            return;
        }
    }

    private static void showNotes() {
        System.out.println();
        if (NOTES.isEmpty()) {
            System.out.println("There are no saved notes.");
            return;
        }

        printNotesList();
        while (running) {
            String choice = readLine("Choose a note to show or enter '0' to return: ");
            if (choice == null || choice.trim().equals("0")) {
                return;
            }

            int index = parseIndex(choice, NOTES.size());
            if (index == -1) {
                System.out.println("Invalid selection. Please enter a number from 1 to " + NOTES.size() + ".");
                continue;
            }

            Note note = NOTES.get(index);
            System.out.println();
            System.out.println("---- " + note.getTitle() + " ----");
            System.out.println("Created: " + note.getCreatedAt());
            System.out.println();
            System.out.println(note.getContent());
            System.out.println("------------------------------");
            readLine("Press Enter to return to the main menu...");
            return;
        }
    }

    private static void exportNote() {
        System.out.println();
        if (NOTES.isEmpty()) {
            System.out.println("There are no notes to export.");
            return;
        }

        printNotesList();
        while (running) {
            String choice = readLine("Choose a note to export or enter '0' to return: ");
            if (choice == null || choice.trim().equals("0")) {
                return;
            }

            int index = parseIndex(choice, NOTES.size());
            if (index == -1) {
                System.out.println("Invalid selection. Please enter a number from 1 to " + NOTES.size() + ".");
                continue;
            }

            Note note = NOTES.get(index);
            try {
                Path exportDirectory = Path.of("export");
                Files.createDirectories(exportDirectory);
                Path exportFile = exportDirectory.resolve(note.getTitle() + ".txt").normalize();
                if (!exportFile.getParent().equals(exportDirectory.toAbsolutePath().normalize())
                        && !exportFile.getParent().equals(exportDirectory.normalize())) {
                    System.out.println("The selected title cannot be used as a file name.");
                    return;
                }
                Files.writeString(exportFile, note.getContent(), StandardCharsets.UTF_8);
                System.out.println("The note has been exported successfully!");
                System.out.println("You can find it in the 'export' directory.");
            } catch (IOException | InvalidPathException e) {
                System.out.println("The note could not be exported: " + e.getMessage());
            }
            return;
        }
    }

    private static void printNotesList() {
        System.out.println("Saved notes:");
        for (int i = 0; i < NOTES.size(); i++) {
            Note note = NOTES.get(i);
            System.out.println((i + 1) + "- " + note.getTitle() + "    " + note.getCreatedAt());
        }
    }

    private static int parseIndex(String input, int size) {
        try {
            int selected = Integer.parseInt(input.trim());
            if (selected < 1 || selected > size) {
                return -1;
            }
            return selected - 1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static boolean isValidTitle(String title) {
        if (title.isBlank() || title.length() > 80 || title.endsWith(".") || title.endsWith(" ")) {
            return false;
        }

        String invalidCharacters = "\\/:*?\"<>|";
        for (int i = 0; i < title.length(); i++) {
            char ch = title.charAt(i);
            if (ch < 32 || invalidCharacters.indexOf(ch) >= 0) {
                return false;
            }
        }

        String firstPart = title.split("\\.", 2)[0].toUpperCase(Locale.ROOT);
        return !RESERVED_NAMES.contains(firstPart);
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        if (!INPUT.hasNextLine()) {
            running = false;
            return null;
        }
        return INPUT.nextLine();
    }
}
