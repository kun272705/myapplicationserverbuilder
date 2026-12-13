package com.mycompany.myappserver;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MyRouter implements Router {

  static Logger logger = LoggerFactory.getLogger(MyRouter.class);

  Path appRoot;

  public MyRouter(Path appRoot) {

    appRoot = appRoot;

  }

  public void buildRouterTable() {

  }

}

