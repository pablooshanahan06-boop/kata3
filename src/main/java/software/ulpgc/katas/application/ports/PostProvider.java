package software.ulpgc.katas.application.ports;

import software.ulpgc.katas.application.domain.Post;

import java.util.List;

public interface PostProvider {
    List<Post> fetchAll() throws ServiceCommunicationException;
}
