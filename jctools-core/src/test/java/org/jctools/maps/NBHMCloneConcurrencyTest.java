package org.jctools.maps;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.Map;

import static org.junit.Assert.assertNotNull;

public class NBHMCloneConcurrencyTest
{
    @Test
    public void cloneShouldNotThrowNpeOnConcurrentRemove() throws Exception
    {
        NonBlockingHashMap<String, String> map = new NonBlockingHashMap<>();
        for (int i = 0; i < 8; i++)
        {
            map.put("k" + i, "v" + i);
        }

        Thread remover = new Thread(() ->
        {
            for (int i = 0; i < 8; i++)
            {
                map.remove("k" + i);
            }
        });
        remover.start();

        Object cloned = map.clone();
        remover.join();
        assertNotNull(cloned);
    }

    @Test
    public void identityMapCloneShouldNotThrowNpeOnConcurrentRemove() throws Exception
    {
        NonBlockingIdentityHashMap<String, String> map = new NonBlockingIdentityHashMap<>();
        String[] keys = new String[8];
        for (int i = 0; i < 8; i++)
        {
            keys[i] = "k" + i;
            map.put(keys[i], "v" + i);
        }

        Thread remover = new Thread(() ->
        {
            for (int i = 0; i < 8; i++)
            {
                map.remove(keys[i]);
            }
        });
        remover.start();

        Object cloned = map.clone();
        remover.join();
        assertNotNull(cloned);
    }

    @Test
    public void longMapCloneShouldNotThrowNpeOnConcurrentRemove() throws Exception
    {
        NonBlockingHashMapLong<String> map = new NonBlockingHashMapLong<>();
        for (long i = 0; i < 8; i++)
        {
            map.put(i, "v" + i);
        }

        Thread remover = new Thread(() ->
        {
            for (long i = 0; i < 8; i++)
            {
                map.remove(i);
            }
        });
        remover.start();

        Object cloned = map.clone();
        remover.join();
        assertNotNull(cloned);
    }

    @Test
    public void serializeShouldNotThrowNpeOnConcurrentRemove() throws Exception
    {
        NonBlockingHashMap<String, String> map = new NonBlockingHashMap<>();
        for (int i = 0; i < 8; i++)
        {
            map.put("k" + i, "v" + i);
        }

        Thread remover = new Thread(() ->
        {
            for (int i = 0; i < 8; i++)
            {
                map.remove("k" + i);
            }
        });
        remover.start();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos))
        {
            oos.writeObject(map);
        }
        remover.join();

        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray())))
        {
            Map<?, ?> restored = (Map<?, ?>) ois.readObject();
            assertNotNull(restored);
        }
    }
}
