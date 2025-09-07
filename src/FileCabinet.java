import java.util.*;

/**
W odpowiedzi na zainteresowanie naszą ofertą pracy chcielibyśmy zaprosić do pierwszego etapu rekrutacji na stanowisko
 Junior Java Developer w firmie Horus.
 */

/**
 Prosimy o wykonanie zadania bez korzystania z pomocy. Zadanie należy umieścić na jednej z dostępnych platform
 (np. github, gitlab, bitbucket, etc.).
 */


 /**
Poniżej przekazujemy zadanie z prośbą o analizę poniższego kodu i samodzielne zaimplementowanie metod
 findFolderByName, findFolderBySize, count w klasie FileCabinet-
 najchętniej unikając powielania kodu i umieszczając całą logikę w klasie FileCabinet.
 Z uwzględnieniem w analizie i implementacji interfejsu MultiFolder!
*/

interface Cabinet {
    // zwraca dowolny element o podanej nazwie
    Optional<Folder> findFolderByName(String name);

    // zwraca wszystkie foldery podanego rozmiaru SMALL/MEDIUM/LARGE
    List<Folder> findFoldersBySize(String size);

    //zwraca liczbę wszystkich obiektów tworzących strukturę
    int count();
}

interface Folder {
    String getName();
    String getSize();
}

interface MultiFolder extends Folder {
    List<Folder> getFolders();
}


public class FileCabinet implements Cabinet {
    private List<Folder> folders;

    public FileCabinet(List<Folder> folders) {
        this.folders = folders != null ? folders : new ArrayList<>();
    }

    @Override
    public Optional<Folder> findFolderByName(String name) {
        if (name == null || folders == null) {
            return Optional.empty();
        }

        // sprawdza glowne foldery
        for (Folder folder : folders) {
            Optional<Folder> foundFolder = searchFolderByName(folder, name);
            if (foundFolder.isPresent()) {
                return foundFolder;
            }
        }

        return Optional.empty();
    }

    @Override
    public List<Folder> findFoldersBySize(String size) {
        if (size == null || folders == null) {
            return Collections.emptyList();
        }

        List<Folder> result = new ArrayList<>();

        // przeszukujemy wszystkie foldery glowne i ich zawartosc
        for (Folder folder : folders) {
            searchFoldersBySize(folder, size, result);
        }

        return result;
    }

    @Override
    public int count() {
        if (folders == null) {
            return 0;
        }

        int totalCount = 0;

        // liczenie folderow i ich zawartosci
        for (Folder folder : folders) {
            totalCount += countFoldersRecursive(folder);
        }

        return totalCount;
    }

    // do rekurencyjnego wyszukiwania po nazwie
    private Optional<Folder> searchFolderByName(Folder folder, String name) {
        // zwraca folder jezeli nazwa sie zgadza
        if (folder.getName().equals(name)) {
            return Optional.of(folder);
        }

        // jesli folder jest MultiFolder, szuka w jego podfolderach
        if (folder instanceof MultiFolder) {
            MultiFolder multiFolder = (MultiFolder) folder;
            for (Folder subFolder : multiFolder.getFolders()) {
                Optional<Folder> foundFolder = searchFolderByName(subFolder, name);
                if (foundFolder.isPresent()) {
                    return foundFolder;
                }
            }
        }

        return Optional.empty();
    }

    // do rekurencyjnego wyszukiwania po rozmiarze
    private void searchFoldersBySize(Folder folder, String size, List<Folder> result) {
        isSizeValid(folder);
        // dodaje folder do result jezeli rozmiar sie zgadza
        if (folder.getSize().equals(size)) {
            result.add(folder);
        }

        // jesli folder jest MultiFolder, szuka w jego podfolderach
        if (folder instanceof MultiFolder) {
            MultiFolder multiFolder = (MultiFolder) folder;
            for (Folder subFolder : multiFolder.getFolders()) {
                searchFoldersBySize(subFolder, size, result);
            }
        }
    }

    // do rekurencyjnego liczenia folderow
    private int countFoldersRecursive(Folder folder) {
        // aktualny folder
        int count = 1;

        // jesli folder jest MultiFolder, liczy jego podfoldery
        if (folder instanceof MultiFolder) {
            MultiFolder multiFolder = (MultiFolder) folder;
            for (Folder subFolder : multiFolder.getFolders()) {
                count += countFoldersRecursive(subFolder);
            }
        }

        return count;
    }

    // sprawdza czy rozmiar jest poprawny
    private void isSizeValid(Folder folder) {
        if (!folder.getSize().equals("SMALL") && !folder.getSize().equals("MEDIUM") && !folder.getSize().equals("LARGE")) {
            throw new IllegalArgumentException("Invalid folder size: " + folder.getSize());
        }
    }
}