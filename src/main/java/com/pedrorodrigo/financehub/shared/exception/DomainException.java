package com.pedrorodrigo.financehub.shared.exception;

public abstract class DomainException extends RuntimeException {
  protected DomainException(String message) {
    super(message);
  }
}
