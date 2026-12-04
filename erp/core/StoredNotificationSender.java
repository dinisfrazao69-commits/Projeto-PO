package erp.core;

import java.util.ArrayList;
import java.util.List;

class StoredNotificationSender implements NotificationSender {
    @java.io.Serial
    private static final long serialVersionUID = 202608261200L;

    private final List<String> _messages = new ArrayList<>();

    @Override
    public void send(String message) {
        _messages.add(message);
    }

    List<String> takeMessages() {
        List<String> pending = new ArrayList<>(_messages);
        _messages.clear();
        return pending;
    }
}