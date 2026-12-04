package erp.app.client;

import erp.core.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exception.UnknownClientKeyException;
import erp.core.exception.UnknownClientException;
import java.util.List;

/**
 * Shows a client's pending notifications. Asks for the client's identifier and then
 * presents the notifications received by the client through the default notification
 * mechanism.
 */
class DoShowClientNotifications extends Command<ErpManager> {

  DoShowClientNotifications(ErpManager receiver) {
    super(Label.SHOW_CLIENT_NOTIFICATIONS, receiver);
    addStringField("email", Prompt.clientId());
  }

  @Override
  protected final void execute() throws CommandException {
    String email = stringField("email");

    try {
      List <String> notifications = _receiver.takeClientNotifications(email);
      if (!notifications.isEmpty()) {
        _display.popup(notifications);
      }
    } catch (UnknownClientException e) {
      throw new UnknownClientKeyException(e.getId());
    }
  }
}
