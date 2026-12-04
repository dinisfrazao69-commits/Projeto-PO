package erp.app.basket;

import erp.core.ErpManager;
import erp.core.Basket;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Chooses how the purchase will be split into orders.
 */
class DoSetSplitStrategy extends BasketCommand {

  DoSetSplitStrategy(ErpManager manager, Basket basket) {
    super(Label.SET_SPLIT_STRATEGY, manager, basket);
    addOptionField("strategy", Prompt.splitStrategy(), options(_manager.splitStrategies()));
  }

  @Override
  protected final void execute() throws CommandException {
    String strategyName = optionField("strategy");
    _manager.setBasketStrategy(_receiver, strategyName);
  }
}
