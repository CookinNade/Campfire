package campfire.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A text post written inside one community. A post owns its comments. */
public class Post extends Content implements Likeable {

    private int communityId;
    private Set<String> likes;
    private List<Comment> comments;

    /** Constructor for a new post. */
    public Post(int communityId, String author, String text) {
        super(author, text);
        this.communityId = communityId;
        this.likes = new HashSet<>();
        this.comments = new ArrayList<>();
    }

    /** Constructor for a post loaded from posts.txt. Comments are attached afterwards. */
    public Post(int id, int communityId, String author, String text,
                LocalDateTime createdAt, Set<String> likes) {
        super(id, author, text, createdAt);
        this.communityId = communityId;
        this.likes = new HashSet<>(likes);
        this.comments = new ArrayList<>();
    }

    public int getCommunityId() {
        return communityId;
    }

    public Set<String> getLikes() {
        return new HashSet<>(likes);
    }

    /** The comments of this post, newest last. */
    public List<Comment> getComments() {
        return new ArrayList<>(comments);
    }

    public int getCommentCount() {
        return comments.size();
    }

    public void addComment(Comment comment) {
        if (comment != null) {
            comments.add(comment);
        }
    }

    @Override
    public void toggleLike(String username) {
        if (username == null || username.trim().isEmpty()) {
            return;
        }
        if (isLikedBy(username)) {
            likes.removeIf(name -> name.equalsIgnoreCase(username));
        } else {
            likes.add(username);
        }
    }

    @Override
    public int getLikeCount() {
        return likes.size();
    }

    public boolean isLikedBy(String username) {
        if (username == null) {
            return false;
        }
        for (String name : likes) {
            if (name.equalsIgnoreCase(username)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String toRecord() {
        return buildRecord(
                String.valueOf(getId()),
                String.valueOf(communityId),
                author,
                text,
                createdAt.toString(),
                joinValues(likes));
    }

    @Override
    public String getDisplayText() {
        StringBuilder builder = new StringBuilder();
        builder.append("@").append(author)
               .append(" - ").append(getFormattedTime())
               .append("\n").append(text)
               .append("\n").append(getLikeCount()).append(" like")
               .append(getLikeCount() == 1 ? "" : "s")
               .append(", ").append(getCommentCount()).append(" comment")
               .append(getCommentCount() == 1 ? "" : "s");
        return builder.toString();
    }
}