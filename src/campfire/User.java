package campfire.model;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A registered member of Campfire. */
public class User extends Entity {

    /** The predefined interests a user may pick from. Static: shared by the whole class. */
    public static final List<String> INTERESTS = List.of(
            "Hiking", "Photography", "Cooking", "Gaming", "Reading",
            "Music", "Movies", "Coding", "Fitness", "Travel",
            "Art", "Science", "Football", "Gardening", "Board Games");

    private String username;
    private String passwordHash;
    private String fullName;
    private String bio;
    private String picturePath;
    private Set<String> interests;

    /** Constructor for a new sign up. */
    public User(String username, String passwordHash) {
        super();
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = username;
        this.bio = "";
        this.picturePath = "";
        this.interests = new HashSet<>();
    }

    /** Constructor for a user loaded from users.txt. */
    public User(int id, String username, String passwordHash, String fullName,
                String bio, String picturePath, Set<String> interests) {
        super(id);
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.bio = bio;
        this.picturePath = picturePath;
        this.interests = new HashSet<>(interests);
    }
}