package com.mycompany.myapplicationserver;

import java.net.URLDecoder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;

@Sharable
public class MyDispatcher extends MyErrorHandler {

  private Logger logger = LoggerFactory.getLogger(MyDispatcher.class);

  private MyRouter router;

  public MyDispatcher(MyRouter router) {

    this.router = router;

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {

    if (msg instanceof Http2HeadersFrame) {

      Http2HeadersFrame headersFrame = (Http2HeadersFrame) msg;

      Http2Headers headers = headersFrame.headers();

      CharSequence path = headers.path();

      String path2 = null;

      if (path != null && path.length() > 0 && path.charAt(0) == '/') {

        try {

          path2 = URLDecoder.decode(path.toString(), "UTF-8");

        } catch (Exception _) {

        }

      }

      if (path2 != null) {

        ChannelHandler handler = router.route(path2);

        if (handler != null) {

          ctx.pipeline().addLast("handler", handler);

        } else {

          throw new Exception("404");

        }

      } else {

        throw new Exception("400");

      }

    }

    ctx.fireChannelRead(msg);

  }

}

