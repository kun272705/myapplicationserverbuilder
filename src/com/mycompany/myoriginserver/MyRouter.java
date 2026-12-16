package com.mycompany.myoriginserver;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandler;

import com.mycompany.myfilehandler.MyFileHandler;

public class MyRouter implements Router {

  private static Logger logger = LoggerFactory.getLogger(MyRouter.class);

  private Path pubDir;

  public MyRouter(Path pubDir) {

    this.pubDir = pubDir;

  }

  public void buildRouterTable() {

  }

  public ChannelHandler route(Path path) {

    return null;

  }

}

