package erp.app.purchase;

import erp.core.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exception.UnknownPurchaseKeyException;
import erp.core.Purchase;
import erp.core.exception.UnknownPurchaseException;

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
    try{
      Purchase purchase = _receiver.searchPurchase(id);
      _display.popup(purchase.toStringDetailed());
    }
    catch (UnknownPurchaseException e){
      throw new UnknownPurchaseKeyException(id);
    }
  }
}
