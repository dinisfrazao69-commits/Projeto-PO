package erp.core;

import java.io.Serializable;

interface NotificationSender extends Serializable {
    void send(String message);
}