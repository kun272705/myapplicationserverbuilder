package com.mycompany.myoriginserver;

import java.net.URLDecoder;
import java.nio.file.Path;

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

  private Logger logger = LoggerFactory.getLogger(MyDispatcher.class);

  private Router router;

  private ChannelHandler errorHandler = new MyErrorHandler();

  public MyDispatcher(Router router) {

    this.router = router;

  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {

    ctx.pipeline().addLast(errorHandler);

    ctx.fireExceptionCaught(cause);

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

    if (msg instanceof Http2HeadersFrame) {

      Http2HeadersFrame headersFrame = (Http2HeadersFrame) msg;

      Http2Headers headers = headersFrame.headers();

      CharSequence path = headers.path();

      if (path == null || path.length() == 0 || path.charAt(0) != '/') {

        throw new Exception("403");

      }

      String path2 = path.toString();

      String path3 = URLDecoder.decode(path2, "UTF-8");

      dispatch(ctx, path3);

    }

    ctx.fireChannelRead(msg);

  }

  @Override
  public void dispatch(ChannelHandlerContext ctx, String path) throws Exception {

    ChannelHandler channelHandler = router.route(path);

    if (channelHandler == null) {

      throw new Exception("404");

    }

    ctx.pipeline().addLast(channelHandler);

  }

}

