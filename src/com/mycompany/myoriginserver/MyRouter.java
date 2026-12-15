package com.mycompany.myoriginserver;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandler;

public class MyRouter implements Router {

  private static Logger logger = LoggerFactory.getLogger(MyRouter.class);

  public MyRouter(Path wwwRoot) {

  }

  public void buildRouterTable() {

  }

  public ChannelHandler route(Path path) {

    return null;

  }

}

