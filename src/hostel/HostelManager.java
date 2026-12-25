
package hostel;

import java.util.ArrayList;

public class HostelManager {

    private ArrayList<Student> students;
    private ArrayList<Room> rooms;

    public HostelManager() {
        students = new ArrayList<>();
        rooms = new ArrayList<>();

        rooms.add(new Room(101, 3));
        rooms.add(new Room(102, 3));
        rooms.add(new Room(103, 3));
        rooms.add(new Room(104, 2));
        rooms.add(new Room(105, 2));
    }

    public boolean addStudent(Student student) {
        if (searchStudent(student.getId()) != null) {
            return false;
        }

        students.add(student);
        return true;
    }

    public Student searchStudent(int id) {
        for (Student s : students) {
            if (s.getId() == id) {
                return s;
            }
        }
        return null;
    }

    public boolean deleteStudent(int id) {
        Student student = searchStudent(id);

        if (student == null) {
            return false;
        }

        if (student.getRoomNumber() != 0) {
            Room room = getRoom(student.getRoomNumber());
            if (room != null) {
                room.vacateBed();
            }
        }

        students.remove(student);
        return true;
    }

    public boolean allocateRoom(int studentId, int roomNumber) {
        Student student = searchStudent(studentId);
        Room room = getRoom(roomNumber);

        if (student == null || room == null) {
            return false;
        }

        if (student.getRoomNumber() != 0) {
            return false;
        }

        if (room.allocateBed()) {
            student.setRoomNumber(roomNumber);
            return true;
        }

        return false;
    }

    public boolean vacateRoom(int studentId) {
        Student student = searchStudent(studentId);

        if (student == null || student.getRoomNumber() == 0) {
            return false;
        }

        Room room = getRoom(student.getRoomNumber());

        if (room != null) {
            room.vacateBed();
        }

        student.setRoomNumber(0);
        return true;
    }

    public Room getRoom(int roomNumber) {
        for (Room r : rooms) {
            if (r.getRoomNumber() == roomNumber) {
                return r;
            }
        }
        return null;
    }

    public ArrayList<Student> getStudents() {
        return students;
    }

    public ArrayList<Room> getRooms() {
        return rooms;
    }
}
