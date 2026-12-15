package com.mycompany.myoriginserver;

import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandlerContext;

public class MyDispatcher extends Dispatcher {

  private static Logger logger = LoggerFactory.getLogger(MyDispatcher.class);

  public MyDispatcher(Router router) {

  }

  @Override
  public void dispatch(ChannelHandlerContext ctx, Path path) {

  }

}

