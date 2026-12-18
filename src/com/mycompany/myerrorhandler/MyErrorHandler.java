package com.mycompany.myerrorhandler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http2.Http2FrameStream;

@Sharable
public class MyErrorHandler extends ErrorHandler {

  private Logger logger = LoggerFactory.getLogger(MyErrorHandler.class);

  public MyErrorHandler() {

  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {

  }

  @Override
  public void handleError(ChannelHandlerContext ctx, Http2FrameStream stream, String code) {

  }

}

