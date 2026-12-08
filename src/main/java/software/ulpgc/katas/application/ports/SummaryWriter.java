package software.ulpgc.katas.application.ports;

import software.ulpgc.katas.application.domain.PostSummary;

public interface SummaryWriter {
    void write(PostSummary summary);
}
