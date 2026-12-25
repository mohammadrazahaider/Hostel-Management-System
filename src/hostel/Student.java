
package hostel;

public class Student {
    private int id;
    private String name;
    private String course;
    private String phone;
    private int roomNumber;

    public Student(int id, String name, String course,
                   String phone, int roomNumber) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.phone = phone;
        this.roomNumber = roomNumber;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCourse() {
        return course;
    }

    public String getPhone() {
        return phone;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(int roomNumber) {
        this.roomNumber = roomNumber;
    }
}

