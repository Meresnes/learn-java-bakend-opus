package course.ch01.exceptions;

public class ConfigParser {

    public static int parsePort(String value) throws InvalidConfigException {
        if (value == null) {
            throw new InvalidConfigException("Port is required");
        }
        int port;
        try {
            port = Integer.parseInt(value.strip());
        } catch (NumberFormatException e) {
            throw new InvalidConfigException("Port is not a number: " + value, e);
        }
        if (port < 1 || port > 65535) {
            throw new InvalidConfigException("Port out of range 1..65535: " + port);
        }
        return port;
    }

    public static int portOrDefault(String value, int defaultPort) {
        try {
            return parsePort(value);
        } catch (InvalidConfigException e) {
            return defaultPort;
        }
    }
}
