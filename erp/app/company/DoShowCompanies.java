package erp.app.company;

import erp.core.ErpManager;
import pt.tecnico.uilib.menus.Command;


/**
 * Show all companies (ordered by id).
 */
class DoShowCompanies extends Command<ErpManager> {

  DoShowCompanies(ErpManager receiver) {
    super(Label.SHOW_COMPANIES, receiver);
  }

  @Override
  protected final void execute() {
    _display.popup(_receiver.listCompanies());
  }
}
