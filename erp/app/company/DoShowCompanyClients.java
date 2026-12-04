package erp.app.company;

import erp.core.ErpManager;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import erp.app.exception.UnknownCompanyKeyException;
import erp.core.exception.UnknownCompanyException;

/**
 * 4.2. Show the clients that have interacted with a company (ordered by id).
 */
class DoShowCompanyClients extends Command<ErpManager> {

  DoShowCompanyClients(ErpManager receiver) {
    super(Label.SHOW_COMPANY_CLIENTS, receiver);
    addIntegerField("id", Prompt.companyId());
  }

  @Override
  protected final void execute() throws CommandException {
    int id = integerField("id");

    try {
      _display.popup(_receiver.listCompanyClients(id));
    } catch (UnknownCompanyException e) {
      throw new UnknownCompanyKeyException(e.getId());
    }
  }
}
