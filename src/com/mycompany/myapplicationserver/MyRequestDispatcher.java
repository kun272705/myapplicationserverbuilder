package com.mycompany.myapplicationserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.QueryStringDecoder;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.DefaultHttp2Headers;
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;
import io.netty.util.AsciiString;

@Sharable
public class MyRequestDispatcher extends ChannelInboundHandlerAdapter {

  private Logger logger = LoggerFactory.getLogger(MyRequestDispatcher.class);

  private MyRequestRouter requestRouter;

  public MyRequestDispatcher(MyRequestRouter requestRouter) {

    this.requestRouter = requestRouter;

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {

    if (! (msg instanceof Http2HeadersFrame)) {

      ctx.fireChannelRead(msg);

      return;

    }

    Http2HeadersFrame requestHeadersFrame = (Http2HeadersFrame) msg;

    Http2Headers requestHeaders = requestHeadersFrame.headers();

    CharSequence path = requestHeaders.path();

    if (path == null || path.length() == 0) {

      handleHttpError(ctx, 400);

      return;

    }

    if (path.charAt(0) != '/') {

      handleHttpError(ctx, 403);

      return;

    }

    String path2 = path.toString();

    String path3 = QueryStringDecoder.decodeComponent(path2);

    ChannelHandler handler = requestRouter.route(path3);

    if (handler == null) {

      handleHttpError(ctx, 404);

      return;

    }

    ctx.pipeline().addLast(handler);

    ctx.fireChannelRead(msg);

  }

  @Override
  public void channelReadComplete(ChannelHandlerContext ctx) {

    ctx.flush();

    ctx.fireChannelReadComplete();

  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {

    ctx.close();

    ctx.fireExceptionCaught(cause);

  }

  public void handleHttpError(ChannelHandlerContext ctx, int statusCode) {

    AsciiString statusCode2 = HttpResponseStatus.valueOf(statusCode).codeAsText();

    Http2Headers responseHeaders = new DefaultHttp2Headers().status(statusCode2);

    Http2HeadersFrame responseHeadersFrame = new DefaultHttp2HeadersFrame(responseHeaders, true);

    ctx.write(responseHeadersFrame);

  }

}

