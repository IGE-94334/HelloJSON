package iscte.ista;

public class Student {

    private String name;
    private int studentNumber;

    public Student() {}

    public Student(String name, int studentNumber) {
        this.name = name;
        this.studentNumber = studentNumber;
    }

    public String getName() {
        return name;
    }

    public int getStudentNumber() {
        return studentNumber;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setStudentNumber(int studentNumber) {
        this.studentNumber = studentNumber;
    }

    /**
     * CSV com 2 colunas: numero,nome
     */
    public String toCSV() {
        // Nome não deve ter vírgulas; mas se tiver, protege com aspas.
        String safeName = name;
        if (safeName.contains(",") || safeName.contains("\"")) {
            safeName = safeName.replace("\"", "\"\"");
            safeName = "\"" + safeName + "\"";
        }
        return studentNumber + "," + safeName;
    }

    @Override
    public String toString() {
        return "Student{name='" + name + "', studentNumber=" + studentNumber + "}";
    }
}