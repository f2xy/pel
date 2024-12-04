package io.f2xy.pel.reader;

import io.f2xy.pel.utils.Try;
import io.f2xy.pel.utils.BiCallback;
import io.f2xy.pel.utils.Callback;

import java.io.InputStream;
import java.util.Arrays;

/**
 * 25 Dec 2023
 *
 * @author Hakan GÜR
 * @version 1
 **/
public class BinaryReader implements StreamReader<byte[]>{

    int bufferSize;

    InputStream inputStream;

    Callback<byte[]> callback;
    BiCallback<byte[], Throwable> errorCallback;

    public BinaryReader(int bufferSize) {
        this.bufferSize = bufferSize;
    }

    @Override
    public void setStream(InputStream inputStream) {
        this.inputStream = inputStream;
    }

    @Override
    public void startReadStream() throws Exception {
        final byte[] buffer = new byte[bufferSize];
        int n;
        while ((n = inputStream.read(buffer)) != -1) {
            Try.execute(callback, Arrays.copyOf(buffer, n), errorCallback);
        }
    }

    @Override
    public void setCallback(Callback<byte[]> callback) {
        this.callback = callback;
    }

    @Override
    public void setErrorCallback(BiCallback<byte[], Throwable> callback) {
        this.errorCallback = callback;
    }
}
