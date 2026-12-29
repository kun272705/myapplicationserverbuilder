package com.mycompany.myapplicationserver;

public class MyHttpError extends Exception {

  private static final long serialVersionUID = -8407413932212950898L;

  private int statusCode;

  public MyHttpError(int statusCode) {

    this.statusCode = statusCode;

  }

  public int getStatusCode() {

    return statusCode;

  }

}

