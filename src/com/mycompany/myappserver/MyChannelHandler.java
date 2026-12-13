package com.mycompany.myappserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;

public class MyChannelHandler extends ChannelDuplexHandler {

  static Logger logger = LoggerFactory.getLogger(MyChannelHandler.class);

  Router router;

  public MyChannelHandler(Router router) {

    router = router;

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {

    logger.warn(cause.getMessage(), cause);

    ctx.close();

  }

}

