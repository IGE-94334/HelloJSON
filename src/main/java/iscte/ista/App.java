package iscte.ista;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class App {

    private static final String FIRSTNAMES_F_FILE = "data/firstnames_f.json";
    private static final String FIRSTNAMES_M_FILE = "data/firstnames_m.json";
    private static final String SURNAMES_FILE    = "data/surnames.json";

    // Mantive exatamente como está no enunciado (mesmo tendo “cvs” em vez de “csv”)
    private static final String STUDENTS_CVS_FILE = "data/students.cvs";
    private static final int INITIAL_NUMBER = 21000;

    public static void main(String[] args) throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        // 1) Ler listas do JSON
        List<String> firstF = readStringArray(mapper, FIRSTNAMES_F_FILE);
        List<String> firstM = readStringArray(mapper, FIRSTNAMES_M_FILE);
        List<String> surnames = readStringArray(mapper, SURNAMES_FILE);

        if (firstF.isEmpty() || firstM.isEmpty() || surnames.isEmpty()) {
            throw new IllegalStateException("Um dos ficheiros JSON está vazio (firstnames_f, firstnames_m ou surnames).");
        }

        // Junta nomes próprios num único “pool”
        List<String> allFirstNames = new ArrayList<>(firstF.size() + firstM.size());
        allFirstNames.addAll(firstF);
        allFirstNames.addAll(firstM);

        // 2) Pedir ao utilizador o tamanho da lista
        int n = askPositiveInt("Quantos alunos quer gerar? ");

        // 3) Validar se é possível sem duplicados
        long maxUnique = (long) allFirstNames.size() * (long) surnames.size();
        if (n > maxUnique) {
            throw new IllegalArgumentException(
                    "Pediu " + n + " alunos, mas só existem " + maxUnique +
                            " combinações únicas possíveis (nome próprio × apelido).");
        }

        // 4) Gerar alunos com nomes únicos
        Random rnd = new Random();
        Set<String> usedFullNames = new HashSet<>(n * 2);
        List<Student> students = new ArrayList<>(n);

        int number = INITIAL_NUMBER;

        while (students.size() < n) {
            String first = allFirstNames.get(rnd.nextInt(allFirstNames.size()));
            String last  = surnames.get(rnd.nextInt(surnames.size()));
            String fullName = first + " " + last;

            if (usedFullNames.add(fullName)) { // só entra se ainda não existir
                students.add(new Student(fullName, number));
                number++;
            }
        }

        // 5) Produzir CSV e guardar no ficheiro
        writeCsvFile(Paths.get(STUDENTS_CVS_FILE), students);

        // 6) Também imprimir no ecrã (útil para confirmar rapidamente)
        System.out.println("numero,nome");
        for (Student s : students) {
            System.out.println(s.toCSV());
        }

        System.out.println("\nCSV gravado em: " + STUDENTS_CVS_FILE);
    }

    private static List<String> readStringArray(ObjectMapper mapper, String path) throws IOException {
        return mapper.readValue(new File(path), new TypeReference<List<String>>() {});
    }

    private static int askPositiveInt(String prompt) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();
            try {
                int n = Integer.parseInt(line);
                if (n > 0) return n;
            } catch (NumberFormatException ignored) {}
            System.out.println("Por favor, introduza um inteiro positivo.");
        }
    }

    private static void writeCsvFile(Path outputPath, List<Student> students) throws IOException {
        // garante que a pasta "data" existe
        Path parent = outputPath.getParent();
        if (parent != null) Files.createDirectories(parent);

        List<String> lines = new ArrayList<>(students.size() + 1);
        lines.add("numero,nome"); // cabeçalho (CSV com 2 colunas)
        for (Student s : students) {
            lines.add(s.toCSV());
        }

        Files.write(outputPath, lines, StandardCharsets.UTF_8);
    }
}