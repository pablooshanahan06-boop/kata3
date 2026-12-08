package software.ulpgc.katas.application.domain;

public record Post(int userId, int id, String title, String body) {
    public static Post of(int userId, int id, String title, String body) {
        return new Post(userId, id, title, body);
    }
}
