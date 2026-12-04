package erp.app.purchase;

import erp.core.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Show all purchases (ordered by id).
 */
class DoShowPurchases extends Command<ErpManager> {

  DoShowPurchases(ErpManager receiver) {
    super(Label.SHOW_PURCHASES, receiver);
  }

  @Override
  protected final void execute() {
    _display.popup(_receiver.listPurchases());
  }
}
