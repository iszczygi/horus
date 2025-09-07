import java.util.*;

public class TestFileCabinet {
    public static void main(String[] args) {
        // Tworzenie przykładowych folderów
        Folder documents = new SimpleFolder("documents", "MEDIUM");
        Folder images = new SimpleFolder("images", "LARGE");
        Folder config = new SimpleFolder("config", "SMALL");

        // Tworzenie MultiFolder z podfolderami
        List<Folder> projectFolders = Arrays.asList(
                new SimpleFolder("frontend", "MEDIUM"),
                new SimpleFolder("backend", "LARGE"),
                new SimpleFolder("database", "SMALL")
        );
        Folder projects = new MultiFolderImpl("projects", "LARGE", projectFolders);

        // Tworzenie kolejnego MultiFolder z zagnieżdżeniem
        List<Folder> backendSubFolders = Arrays.asList(
                new SimpleFolder("api", "SMALL"),
                new SimpleFolder("service", "MEDIUM")
        );
        Folder backendDetailed = new MultiFolderImpl("backend_detailed", "LARGE", backendSubFolders);

        List<Folder> detailedProjectFolders = Arrays.asList(
                new SimpleFolder("ui", "SMALL"),
                backendDetailed
        );
        Folder detailedProjects = new MultiFolderImpl("detailed_projects", "LARGE", detailedProjectFolders);

        // Tworzenie szafy plikowej z folderami
        List<Folder> allFolders = Arrays.asList(documents, images, projects, config, detailedProjects);
        FileCabinet cabinet = new FileCabinet(allFolders);

        // Test 1: Wyszukiwanie po nazwie
        System.out.println("=== TEST WYSZUKIWANIA PO NAZWIE ===");

        // Szukanie istniejącego folderu
        Optional<Folder> foundDoc = cabinet.findFolderByName("documents");
        System.out.println("Znaleziony folder 'documents': " +
                (foundDoc.isPresent() ? foundDoc.get().getName() : "Nie znaleziono"));

        // Szukanie folderu w zagnieżdżeniu
        Optional<Folder> foundBackend = cabinet.findFolderByName("backend");
        System.out.println("Znaleziony folder 'backend': " +
                (foundBackend.isPresent() ? foundBackend.get().getName() : "Nie znaleziono"));

        // Szukanie głęboko zagnieżdżonego folderu
        Optional<Folder> foundApi = cabinet.findFolderByName("api");
        System.out.println("Znaleziony folder 'api': " +
                (foundApi.isPresent() ? foundApi.get().getName() : "Nie znaleziono"));

        // Szukanie nieistniejącego folderu
        Optional<Folder> foundNonexistent = cabinet.findFolderByName("nonexistent");
        System.out.println("Znaleziony folder 'nonexistent': " +
                (foundNonexistent.isPresent() ? "Znaleziono" : "Nie znaleziono"));

        // Test 2: Wyszukiwanie po rozmiarze
        System.out.println("\n=== TEST WYSZUKIWANIA PO ROZMIARZE ===");

        List<Folder> smallFolders = cabinet.findFoldersBySize("SMALL");
        System.out.println("Foldery SMALL (" + smallFolders.size() + "):");
        for (Folder folder : smallFolders) {
            System.out.println("  - " + folder.getName() + " (" + folder.getSize() + ")");
        }

        List<Folder> mediumFolders = cabinet.findFoldersBySize("MEDIUM");
        System.out.println("Foldery MEDIUM (" + mediumFolders.size() + "):");
        for (Folder folder : mediumFolders) {
            System.out.println("  - " + folder.getName() + " (" + folder.getSize() + ")");
        }

        List<Folder> largeFolders = cabinet.findFoldersBySize("LARGE");
        System.out.println("Foldery LARGE (" + largeFolders.size() + "):");
        for (Folder folder : largeFolders) {
            System.out.println("  - " + folder.getName() + " (" + folder.getSize() + ")");
        }

        // Test 3: Zliczanie wszystkich elementów
        System.out.println("\n=== TEST ZLICZANIA ===");
        int totalCount = cabinet.count();
        System.out.println("Łączna liczba folderów: " + totalCount);

        // Test 4: Pusta szafa plikowa
        System.out.println("\n=== TEST PUSTEJ SZAFY ===");
        FileCabinet emptyCabinet = new FileCabinet(null);
        System.out.println("Liczba folderów w pustej szafie: " + emptyCabinet.count());

        Optional<Folder> emptySearch = emptyCabinet.findFolderByName("test");
        System.out.println("Wyszukiwanie w pustej szafie: " + emptySearch.isPresent());
    }
}

// Implementacje interfejsów do testów
class SimpleFolder implements Folder {
    private String name;
    private String size;

    public SimpleFolder(String name, String size) {
        this.name = name;
        this.size = size;
    }

    @Override
    public String getName() { return name; }

    @Override
    public String getSize() { return size; }

    @Override
    public String toString() {
        return name + " (" + size + ")";
    }
}

class MultiFolderImpl extends SimpleFolder implements MultiFolder {
    private List<Folder> folders;

    public MultiFolderImpl(String name, String size, List<Folder> folders) {
        super(name, size);
        this.folders = folders != null ? folders : new ArrayList<>();
    }

    @Override
    public List<Folder> getFolders() { return folders; }

    @Override
    public String toString() {
        return super.toString() + " [MultiFolder: " + folders.size() + " subfolders]";
    }
}