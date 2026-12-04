package erp.app.purchase;

import erp.core.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exception.UnknownPurchaseKeyException;
import erp.core.Purchase;

/** 
 * Shows a purchase followed by each of its orders in detail.
 */
class DoShowPurchase extends Command<ErpManager> {

  DoShowPurchase(ErpManager receiver) {
    super(Label.SHOW_PURCHASE, receiver);
    addIntegerField("purchaseId", Prompt.purchaseId());
  }

  @Override
  protected final void execute() throws CommandException {
    int id = integerField("purchaseId");
    Purchase purchase = _receiver.searchPurchase(id);

    if (purchase == null) {
      throw new UnknownPurchaseKeyException(id);
    }

    _display.popup(purchase.toStringDetailed());
  }
}
