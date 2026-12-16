package com.mycompany.myoriginserver;

import java.net.URLDecoder;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;

import com.mycompany.myerrorhandler.MyErrorHandler;

@Sharable
public class MyDispatcher extends Dispatcher {

  private static Logger logger = LoggerFactory.getLogger(MyDispatcher.class);

  private Router router;

  private ChannelHandler badRequestHandler = new MyErrorHandler(400);
  private ChannelHandler notFoundHandler = new MyErrorHandler(404);
  private ChannelHandler internalServerErrorHandler = new MyErrorHandler(500);

  public MyDispatcher(Router router) {

    this.router = router;

  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {

    ChannelHandler errorHandler;

    switch(cause.getMessage()) {

      case "400": errorHandler = badRequestHandler; break;
      case "404": errorHandler = notFoundHandler; break;
      default: errorHandler = internalServerErrorHandler;

    }

    ctx.pipeline().addLast(errorHandler);
    ctx.fireExceptionCaught(cause);

  }

  @Override
  public void dispatch(ChannelHandlerContext ctx, Path path) throws Exception {

    ChannelHandler channelHandler = router.route(path);

    if (channelHandler == null) {

      throw new Exception("404");

    }

    ctx.pipeline().addLast(channelHandler);

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

    if (msg instanceof Http2HeadersFrame) {

      Http2HeadersFrame http2HeadersFrame = (Http2HeadersFrame) msg;

      Http2Headers http2Headers = http2HeadersFrame.headers();

      CharSequence path = http2Headers.path();

      if (path == null || path.length() == 0 || path.charAt(0) != '/') {

        throw new Exception("400");

      }

      String path2 = URLDecoder.decode(path.toString(), "UTF-8");

      Path path3 = Paths.get(path2);

      dispatch(ctx, path3);

    }

    ctx.fireChannelRead(msg);

  }

}

