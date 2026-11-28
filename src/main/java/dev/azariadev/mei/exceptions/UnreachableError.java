package dev.azariadev.mei.exceptions;

public class UnreachableError extends AssertionError {
  public UnreachableError (Class class_) {
    super("Reached an unimplemented case for type " + class_.getName());
  }
}
