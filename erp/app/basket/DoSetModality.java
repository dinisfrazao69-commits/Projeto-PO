package erp.app.basket;

import erp.core.ErpManager;
import erp.core.Basket;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Chooses the modality every order of this purchase will travel under, which
 * fixes both what the transport costs and how long it takes.
 *
 * <p>Only the modalities with a tariff defined are offered, so the choice always
 * resolves to a usable rate.</p>
 */
class DoSetModality extends BasketCommand {

  DoSetModality(ErpManager manager, Basket basket) {
    super(Label.SET_MODALITY, manager, basket, x -> manager.shippingModalities().isEmpty() == false);
    addOptionField("modality", Prompt.modality(), options(_manager.shippingModalities()));
  }

  @Override
  protected final void execute() throws CommandException {
    String modalityName = optionField("modality");
    _manager.setBasketShippingRate(_receiver, modalityName);
  }
}
