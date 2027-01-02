package com.mycompany.myapplicationserver;

import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http2.Http2Headers;
import io.netty.handler.codec.http2.Http2HeadersFrame;
import io.netty.handler.codec.http2.Http2DataFrame;
import io.netty.handler.codec.http2.DefaultHttp2Headers;
import io.netty.handler.codec.http2.DefaultHttp2HeadersFrame;
import io.netty.handler.codec.http2.DefaultHttp2DataFrame;
import io.netty.util.AsciiString;

@Sharable
public class MyFileHandler extends ChannelInboundHandlerAdapter {

  private Logger logger = LoggerFactory.getLogger(MyFileHandler.class);

  private AsciiString contentType;

  private AsciiString eTag;

  private byte[] content;

  public MyFileHandler(Path path) throws Exception {

    String path2 = path.toString();
    String contentType = URLConnection.guessContentTypeFromName(path2);
    this.contentType = new AsciiString(contentType);

    content = Files.readAllBytes(path);

    byte[] digest = MessageDigest.getInstance("SHA-256").digest(content);
    String digest2 = HexFormat.of().formatHex(digest);
    eTag = new AsciiString(digest2);

  }

  @Override
  public void channelRead(ChannelHandlerContext ctx, Object msg) {

    if (! (msg instanceof Http2HeadersFrame)) {

      ctx.fireChannelRead(msg);

      return;

    }

    Http2HeadersFrame requestHeadersFrame = (Http2HeadersFrame) msg;

    Http2Headers requestHeaders = requestHeadersFrame.headers();

    CharSequence method = requestHeaders.method();

    if (method == null || method.length() == 0) {

      handleHttpError(ctx, 400);

      return;

    }

    if (
      AsciiString.contentEquals(method, HttpMethod.HEAD.asciiName()) ||
      AsciiString.contentEquals(method, HttpMethod.GET.asciiName())
    ) {

    } else {

      handleHttpError(ctx, 501);

      return;

    }

    CharSequence ifNoneMatch = requestHeaders.get(HttpHeaderNames.IF_NONE_MATCH);

    int statusCode = (ifNoneMatch != null && AsciiString.containsIgnoreCase(ifNoneMatch, eTag)) ? 304 : 200;

    AsciiString statusCode2 = HttpResponseStatus.valueOf(statusCode).codeAsText();

    Http2Headers responseHeaders = new DefaultHttp2Headers().status(statusCode2);
    responseHeaders.set(HttpHeaderNames.CONTENT_TYPE, contentType);
    responseHeaders.set(HttpHeaderNames.ETAG, eTag);

    if (statusCode == 200) {

      if (AsciiString.contentEquals(method, HttpMethod.HEAD.asciiName())) {

        Http2HeadersFrame responseHeadersFrame = new DefaultHttp2HeadersFrame(responseHeaders, true);

        ctx.write(responseHeadersFrame);

      } else {

        Http2HeadersFrame responseHeadersFrame = new DefaultHttp2HeadersFrame(responseHeaders);

        ByteBuf content2 = Unpooled.wrappedBuffer(content);

        Http2DataFrame responseDataFrame = new DefaultHttp2DataFrame(content2, true);

        ctx.write(responseHeadersFrame);
        ctx.write(responseDataFrame);

      }

    } else {

      Http2HeadersFrame responseHeadersFrame = new DefaultHttp2HeadersFrame(responseHeaders, true);

      ctx.write(responseHeadersFrame);

    }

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

