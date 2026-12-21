package com.mycompany.myerrorhandler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http2.Http2FrameStream;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.Http2DataFrame;
import io.netty.handler.codec.http2.DefaultHttp2Headers;
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;
import io.netty.handler.codec.http2.DefaultHttp2DataFrame;

@Sharable
public class MyErrorHandler extends ErrorHandler {

  private Logger logger = LoggerFactory.getLogger(MyErrorHandler.class);

  @Override
  public void handleError(ChannelHandlerContext ctx, Object msg, int status) {

    Http2HeadersFrame headersFrame = (Http2HeadersFrame) msg;

    Http2FrameStream stream = headersFrame.stream();

    Http2Headers headers = headersFrame.headers();

    String content = HttpResponseStatus.valueOf(status).toString() + "\n";

    byte[] bytes = {};

    try {

      bytes = content.getBytes("UTF-8");

    } catch (Exception _) {

    }

    String contentType = "text/plain";

    int contentLength = bytes.length;

    Http2Headers headers2 = new DefaultHttp2Headers();
    headers2.status(String.valueOf(status));
    headers2.set(HttpHeaderNames.CONTENT_TYPE, contentType);
    headers2.set(HttpHeaderNames.CONTENT_LENGTH, String.valueOf(contentLength));

    Http2HeadersFrame headersFrame2 = new DefaultHttp2HeadersFrame(headers2);

    Http2DataFrame dataFrame2 = new DefaultHttp2DataFrame(Unpooled.copiedBuffer(bytes), true);

    ctx.write(headersFrame2.stream(stream));
    ctx.writeAndFlush(dataFrame2.stream(stream));

    logger.info("{} {} {} {}", ctx.channel().remoteAddress(), headers.method(), headers.path(), status);

  }

  @Override
  public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {

    logger.warn("{} {} {} {}", ctx.channel().remoteAddress(), "-", "-", "-", cause);

  }

}

