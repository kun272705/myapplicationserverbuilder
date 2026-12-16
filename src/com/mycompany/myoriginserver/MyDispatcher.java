package com.mycompany.myoriginserver;

import java.net.URLDecoder;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;

@Sharable
public class MyDispatcher extends Dispatcher {

  private static Logger logger = LoggerFactory.getLogger(MyDispatcher.class);

  private Router router;

  public MyDispatcher(Router router) {

    this.router = router;

  }

  @Override
  public void dispatch(ChannelHandlerContext ctx, Path path) throws Exception {

    ChannelHandler channelHandler = router.route(path);

    if (channelHandler == null) {

      throw new Exception(HttpResponseStatus.NOT_FOUND.toString());

    } else {

      ctx.pipeline().addLast(channelHandler);

    }

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

    if (msg instanceof Http2HeadersFrame) {

      Http2HeadersFrame http2HeadersFrame = (Http2HeadersFrame) msg;

      Http2Headers http2Headers = http2HeadersFrame.headers();

      String path = http2Headers.path().toString();

      if (path == null || path.isEmpty() || path.charAt(0) != '/') {

        throw new Exception(HttpResponseStatus.BAD_REQUEST.toString());

      }

      String path2 = URLDecoder.decode(path, "UTF-8");

      Path path3 = Paths.get(path2);

      dispatch(ctx, path3);

    }

  }

}

