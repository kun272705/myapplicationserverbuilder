package com.mycompany.myoriginserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelHandler.Sharable;

@Sharable
public class MyErrorHandler extends ChannelInboundHandlerAdapter {

  private static Logger logger = LoggerFactory.getLogger(MyErrorHandler.class);

  public MyErrorHandler(int code) {

  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {

  }

}

