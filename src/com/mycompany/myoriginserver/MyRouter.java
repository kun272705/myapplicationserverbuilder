package com.mycompany.myoriginserver;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MyRouter implements Router {

  private static Logger logger = LoggerFactory.getLogger(MyRouter.class);

  private Path appRoot;

  public MyRouter(Path appRoot) {

    appRoot = appRoot;

  }

  public void buildRouterTable() {

  }

}

