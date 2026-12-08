package software.ulpgc.katas.application.ports;

import java.net.URI;
import java.time.Duration;

public final class ServiceCommunicationException extends RuntimeException {
    public enum Reason { HTTP_ERROR, CONNECTION_FAILURE, MALFORMED_RESPONSE }

    private final Reason reason;
    private final URI endpoint;

    private ServiceCommunicationException(Reason reason, URI endpoint, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
        this.endpoint = endpoint;
    }

    public static ServiceCommunicationException httpError(URI endpoint, int statusCode) {
        return new ServiceCommunicationException(Reason.HTTP_ERROR, endpoint,
                "Service answered with HTTP " + statusCode + " (expected 200)", null);
    }

    public static ServiceCommunicationException timeout(URI endpoint, Duration limit, Throwable cause) {
        return new ServiceCommunicationException(Reason.CONNECTION_FAILURE, endpoint,
                "Timed out after " + limit.toSeconds() + " s waiting for the service", cause);
    }

    public static ServiceCommunicationException connectionFailure(URI endpoint, Throwable cause) {
        return new ServiceCommunicationException(Reason.CONNECTION_FAILURE, endpoint,
                "Could not connect to the service: " + describe(cause), cause);
    }

    public static ServiceCommunicationException malformedResponse(URI endpoint, Throwable cause) {
        return new ServiceCommunicationException(Reason.MALFORMED_RESPONSE, endpoint,
                "Response body is not the expected JSON array of posts: " + describe(cause), cause);
    }

    public Reason reason() {
        return reason;
    }

    public URI endpoint() {
        return endpoint;
    }

    private static String describe(Throwable cause) {
        if (cause == null) return "empty body";
        String message = cause.getMessage();
        return message == null ? cause.getClass().getSimpleName() : message.lines().findFirst().orElse(message);
    }
}
