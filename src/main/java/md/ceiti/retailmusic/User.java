package md.ceiti.retailmusic;

public class User {

    private int userId;
    private String username;
    private String firstName;
    private String lastName;
    private String dateOfBirth;
    private String genre;
    private String phoneNumber;
    private String email;
    private String password;

    public User(int userId, String username, String firstName, String lastName,
                String dateOfBirth, String genre, String phoneNumber,
                String email, String password) {

        this.userId = userId;
        this.username = username;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.genre = genre;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.password = password;
    }

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public String getGenre() {
        return genre;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
}
