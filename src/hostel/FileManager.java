
package hostel;

import java.io.*;
import java.util.ArrayList;

public class FileManager {

    private static final String FILE_NAME = "students.txt";

    public static void saveStudents(ArrayList<Student> students) {

        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {

            for (Student s : students) {
                writer.println(
                        s.getId() + "," +
                                s.getName() + "," +
                                s.getCourse() + "," +
                                s.getPhone() + "," +
                                s.getRoomNumber()
                );
            }

        } catch (IOException e) {
            System.out.println("Error saving student data.");
        }
    }

    public static ArrayList<Student> loadStudents() {

        ArrayList<Student> students = new ArrayList<>();

        File file = new File(FILE_NAME);

        if (!file.exists()) {
            return students;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = reader.readLine()) != null) {

                String[] data = line.split(",", -1);

                if (data.length == 5) {
                    Student s = new Student(
                            Integer.parseInt(data[0]),
                            data[1],
                            data[2],
                            data[3],
                            Integer.parseInt(data[4])
                    );

                    students.add(s);
                }
            }

        } catch (Exception e) {
            System.out.println("Error loading student data.");
        }

        return students;
    }
}
