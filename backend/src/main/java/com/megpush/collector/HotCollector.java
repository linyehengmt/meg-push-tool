package com.megpush.collector;

import com.megpush.model.HotItem;
import java.util.List;

public interface HotCollector {
    String getSourceName();
    String getDisplayName();
    List<HotItem> collect(int limit);
}
