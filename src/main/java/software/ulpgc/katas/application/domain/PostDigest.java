package software.ulpgc.katas.application.domain;

public record PostDigest(int id, int userId, String title, int titleWords, int bodyWords) {
    public static PostDigest of(int id, int userId, String title, int titleWords, int bodyWords) {
        return new PostDigest(id, userId, title, titleWords, bodyWords);
    }
}
