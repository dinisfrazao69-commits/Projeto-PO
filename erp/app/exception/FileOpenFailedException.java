package erp.app.exception;

import erp.core.exception.UnavailableFileException;
import pt.tecnico.uilib.menus.CommandException;

/**
 * Represents an error indicating that there was an error while
 * processing a file with a serialized application.
 */
public class FileOpenFailedException extends CommandException {
  @java.io.Serial
  private static final long serialVersionUID = 202607021200L;

  public FileOpenFailedException(UnavailableFileException cause) {
    super(Message.problemOpeningFile(cause.getMessage()), cause);
  }
}
