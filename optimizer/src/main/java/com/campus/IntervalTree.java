package com.campus;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class IntervalTree {

    private static class Node {
        long start;
        long end;
        long maxEnd;
        Node left;
        Node right;

        Node(long start, long end) {
            this.start = start;
            this.end = end;
            this.maxEnd = end;
        }
    }

    private Node root;

    public void insert(long start, long end) {
        root = insertRec(root, start, end);
    }

    public void insert(LocalDateTime start, LocalDateTime end) {
        insert(start.toEpochSecond(ZoneOffset.UTC), end.toEpochSecond(ZoneOffset.UTC));
    }

    private Node insertRec(Node node, long start, long end) {
        if (node == null) {
            return new Node(start, end);
        }
        if (start < node.start) {
            node.left = insertRec(node.left, start, end);
        } else {
            node.right = insertRec(node.right, start, end);
        }
        if (end > node.maxEnd) {
            node.maxEnd = end;
        }
        return node;
    }

    public boolean hasConflict(long start, long end) {
        return searchConflict(root, start, end);
    }

    public boolean hasConflict(LocalDateTime start, LocalDateTime end) {
        return hasConflict(start.toEpochSecond(ZoneOffset.UTC), end.toEpochSecond(ZoneOffset.UTC));
    }

    public boolean isOverlapping(long start, long end) {
        return hasConflict(start, end);
    }

    public boolean isOverlapping(LocalDateTime start, LocalDateTime end) {
        return hasConflict(start, end);
    }

    private boolean searchConflict(Node node, long start, long end) {
        if (node == null) {
            return false;
        }
        if (start < node.end && node.start < end) {
            return true;
        }
        if (node.left != null && node.left.maxEnd > start) {
            return searchConflict(node.left, start, end);
        }
        return searchConflict(node.right, start, end);
    }
}