package com.mycompany.myerrorhandler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelHandler.Sharable;

@Sharable
public class MyErrorHandler extends ChannelInboundHandlerAdapter {

  private Logger logger = LoggerFactory.getLogger(MyErrorHandler.class);

  public MyErrorHandler() {

  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {

    String msg = cause.getMessage();

    String status;

    switch(msg) {

      case "403":
      case "404":
      case "405":

        status = msg;

        break;

      default:

        status = "500";

    }

  }

}

