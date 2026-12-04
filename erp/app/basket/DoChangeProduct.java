package erp.app.basket;

import erp.core.ErpManager;
import erp.core.exception.InsuficientUnitsException;
import erp.core.exception.ProductNotInBasketException;
import erp.core.exception.UnsuppliedProductException;
import erp.core.Basket;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exception.ProductNotSuppliedException;

/**
 * Changes the units of a product in the basket: a positive amount adds, a
 * negative one subtracts, and emptying a line removes the product altogether.
 * One command therefore covers the whole editing of a basket's contents.
 */
class DoChangeProduct extends BasketCommand {

  DoChangeProduct(ErpManager manager, Basket basket) {
    super(Label.CHANGE_PRODUCT, manager, basket);

    addIntegerField("productId", Prompt.productToChange());
    addIntegerField("amount", Prompt.amountToChange());
  }

  @Override
  protected final void execute() throws CommandException {
    int productId = integerField("productId");
    int amount = integerField("amount");

    try{
      int result =_manager.changeBasketProduct(_receiver, productId, amount);
      if (result == 0){
        _display.popup(Message.productRemoved(productId));
      }
      else{
        _display.popup(Message.productChanged(productId, result));
      }
    }
    catch (UnsuppliedProductException e){
      throw new ProductNotSuppliedException(e.getCompanyId(), e.getProductId());
    }
    catch (InsuficientUnitsException e){
      _display.popup(Message.notEnoughInventory(productId));
    }
    catch (ProductNotInBasketException e){
      _display.popup(Message.productNotInBasket(productId));
    }
  }
}
