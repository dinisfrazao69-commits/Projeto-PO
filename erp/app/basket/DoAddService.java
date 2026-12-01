package erp.app.basket;

import erp.core.ErpManager;
import erp.core.Basket;
import pt.tecnico.uilib.menus.CommandException;

/** 
 * Adds an extra service to the purchase. Services combine, and may repeat.
 */
class DoAddService extends BasketCommand {

  DoAddService(ErpManager manager, Basket basket) {
    super(Label.ADD_SERVICE, manager, basket);
  }
  
  @Override
  protected final void execute() throws CommandException {
  }
}
