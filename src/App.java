import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class App {
    private static final String COMMAND_END = "COMMAND_END";
    private static final String COMMAND_END_LEGACY_TYPO = "COMMANDPEND";

    public static void main(String[] args) throws Exception {
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

        printMenu();
        String choice = console.readLine();

        if (choice == null) {
            System.out.println("Program bol ukonceny bez vstupu.");
            return;
        }

        String normalizedChoice = choice.trim();
        if ("1".equals(normalizedChoice)) {
            runFileMode(console);
            return;
        }

        if ("2".equals(normalizedChoice)) {
            runInteractiveMode(console);
            return;
        }

        System.out.println("Neplatna volba. Spusti program znovu a vyber 1 alebo 2.");
    }

    private static void runFileMode(BufferedReader console) throws Exception {
        List<String> txtFiles = listTxtFiles();
        System.out.println("Rezim subor.");
        if (txtFiles.isEmpty()) {
            System.out.println("V projekte sa nenasiel ziaden .txt subor.");
        } else {
            System.out.println("Dostupne .txt subory:");
            for (String file : txtFiles) {
                System.out.println("- " + file);
            }
        }

        System.out.println("Zadaj nazov suboru alebo relativnu cestu:");
        String fileName = console.readLine();

        if (fileName == null || fileName.trim().isEmpty()) {
            System.out.println("Subor nebol zadany.");
            return;
        }

        Path path;
        try {
            path = Path.of(fileName.trim());
        } catch (InvalidPathException exception) {
            System.out.println("Neplatna cesta k suboru.");
            return;
        }

        if (!path.isAbsolute()) {
            path = Path.of("").toAbsolutePath().resolve(path).normalize();
        }

        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            System.out.println("Subor neexistuje: " + path);
            return;
        }

        String input = Files.readString(path, StandardCharsets.UTF_8);
        String output = solve(input);
        System.out.println("Vyhodnotenie:");
        System.out.print(output);
    }

    private static void runInteractiveMode(BufferedReader console) throws Exception {
        System.out.println("Interaktivny rezim.");
        System.out.println("Najprv zadavaj dvojice synonym vo formate: slovo1 slovo2");
        System.out.println("Ked skoncis so synonymami, napis na samostatny riadok " + COMMAND_END + ".");

        DisjointSet synonyms = new DisjointSet(16);
        int synonymPairs = readPairs(console, synonyms, false);
        if (synonymPairs == 0) {
            System.out.println("Nebola zadana ziadna dvojica synonym.");
        }

        List<String> results = new ArrayList<>();
        int queryPairs = readPairs(console, synonyms, true, results);

        if (queryPairs == 0) {
            System.out.println("Neboli zadane ziadne dvojice na vyhodnotenie.");
            return;
        }

        System.out.println("Vyhodnotenie:");
        for (String result : results) {
            System.out.println(result);
        }
    }

    private static void printMenu() {
        System.out.println("Vyber rezim:");
        System.out.println("1 - nacitat vstup zo suboru");
        System.out.println("2 - zadat vstup rucne v konzole");
    }

    private static List<String> listTxtFiles() throws IOException {
        List<String> files = new ArrayList<>();
        try (var paths = Files.list(Path.of("").toAbsolutePath())) {
            paths.filter(path -> Files.isRegularFile(path) && path.getFileName().toString().endsWith(".txt"))
                .sorted()
                .forEach(path -> files.add(path.getFileName().toString()));
        }
        return files;
    }

    private static int readPairs(BufferedReader console, DisjointSet synonyms, boolean evaluateQueries) throws IOException {
        return readPairs(console, synonyms, evaluateQueries, new ArrayList<>());
    }

    private static int readPairs(
        BufferedReader console,
        DisjointSet synonyms,
        boolean evaluateQueries,
        List<String> results
    ) throws IOException {
        int pairCount = 0;

        while (true) {
            String line = console.readLine();
            if (line == null) {
                break;
            }

            String trimmedLine = line.trim();
            if (trimmedLine.isEmpty()) {
                continue;
            }

            if (isEndCommand(trimmedLine)) {
                break;
            }

            String[] parts = trimmedLine.split("\\s+");
            if (parts.length != 2) {
                if (parts.length == 1) {
                    System.out.println("Preskakujem riadok. Vstup obsahoval iba jedno slovo: " + line);
                } else {
                    System.out.println("Preskakujem riadok. Ocakavam presne 2 slova oddelene medzerou: " + line);
                }
                continue;
            }

            String first = normalize(parts[0]);
            String second = normalize(parts[1]);

            if (evaluateQueries) {
                boolean areSynonyms = first.equals(second) || synonyms.connected(first, second);
                results.add(areSynonyms ? "synonyms" : "different");
            } else {
                synonyms.union(first, second);
            }

            pairCount++;
        }

        return pairCount;
    }

    private static boolean isEndCommand(String line) {
        return COMMAND_END.equalsIgnoreCase(line) || COMMAND_END_LEGACY_TYPO.equalsIgnoreCase(line);
    }

    private static String solve(String input) {
        TokenReader reader = new TokenReader(input);
        String testCaseToken = reader.next();

        if (testCaseToken == null) {
            return "";
        }

        int testCases = Integer.parseInt(testCaseToken);
        StringBuilder output = new StringBuilder();

        for (int test = 0; test < testCases; test++) {
            int dictionarySize = reader.nextInt();
            DisjointSet synonyms = new DisjointSet(dictionarySize * 2 + 8);

            for (int i = 0; i < dictionarySize; i++) {
                String first = normalize(reader.next());
                String second = normalize(reader.next());
                synonyms.union(first, second);
            }

            int queryCount = reader.nextInt();
            for (int i = 0; i < queryCount; i++) {
                String first = normalize(reader.next());
                String second = normalize(reader.next());
                boolean areSynonyms = first.equals(second) || synonyms.connected(first, second);
                output.append(areSynonyms ? "synonyms" : "different").append('\n');
            }
        }

        return output.toString();
    }

    private static String normalize(String word) {
        return word.toLowerCase();
    }

    private static final class DisjointSet {
        private final Map<String, Integer> ids = new HashMap<>();
        private int[] parent;
        private int[] size;
        private int nextId;

        private DisjointSet(int initialCapacity) {
            this.parent = new int[Math.max(1, initialCapacity)];
            this.size = new int[Math.max(1, initialCapacity)];
        }

        private void union(String first, String second) {
            int firstId = getId(first);
            int secondId = getId(second);
            int firstRoot = find(firstId);
            int secondRoot = find(secondId);

            if (firstRoot == secondRoot) {
                return;
            }

            if (size[firstRoot] < size[secondRoot]) {
                int tmp = firstRoot;
                firstRoot = secondRoot;
                secondRoot = tmp;
            }

            parent[secondRoot] = firstRoot;
            size[firstRoot] += size[secondRoot];
        }

        private boolean connected(String first, String second) {
            Integer firstId = ids.get(first);
            Integer secondId = ids.get(second);

            if (firstId == null || secondId == null) {
                return false;
            }

            return find(firstId) == find(secondId);
        }

        private int getId(String word) {
            Integer existingId = ids.get(word);
            if (existingId != null) {
                return existingId;
            }

            int newId = nextId++;
            ensureCapacity(newId + 1);
            ids.put(word, newId);
            parent[newId] = newId;
            size[newId] = 1;
            return newId;
        }

        private int find(int node) {
            if (parent[node] != node) {
                parent[node] = find(parent[node]);
            }
            return parent[node];
        }

        private void ensureCapacity(int requiredCapacity) {
            if (requiredCapacity <= parent.length) {
                return;
            }

            int newCapacity = parent.length;
            while (newCapacity < requiredCapacity) {
                newCapacity *= 2;
            }

            int[] newParent = new int[newCapacity];
            int[] newSize = new int[newCapacity];
            System.arraycopy(parent, 0, newParent, 0, parent.length);
            System.arraycopy(size, 0, newSize, 0, size.length);
            parent = newParent;
            size = newSize;
        }
    }

    private static final class TokenReader {
        private final String input;
        private int index;

        private TokenReader(String input) {
            this.input = input;
        }

        private String next() {
            skipWhitespace();
            if (index >= input.length()) {
                return null;
            }

            int start = index;
            while (index < input.length() && !Character.isWhitespace(input.charAt(index))) {
                index++;
            }

            return input.substring(start, index);
        }

        private int nextInt() {
            return Integer.parseInt(next());
        }

        private void skipWhitespace() {
            while (index < input.length() && Character.isWhitespace(input.charAt(index))) {
                index++;
            }
        }
    }
}
