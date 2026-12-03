package erp.app.basket;

import erp.core.ErpManager;
import erp.core.Basket;
import pt.tecnico.uilib.menus.CommandException;

/** Shows the basket: its header followed by one line per product. */
class DoShowBasket extends BasketCommand {

    DoShowBasket(ErpManager manager, Basket basket) {
        super(Label.SHOW_BASKET, manager, basket);
    }

    @Override
    protected final void execute() throws CommandException {
        _display.popup(_receiver.toString());
    }

}
