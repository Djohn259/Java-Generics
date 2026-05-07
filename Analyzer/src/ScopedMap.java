import java.util.HashMap;

/** A ScopedMap is similar to a Map, but with nested scopes. */
public class ScopedMap<K,V> {
	private HashMap<Integer, HashMap<K,V>> scopeMap;
	private int nestingLevel;

    /** makes a ScopedMap that maps no keys to values and is set to the global scope (nesting level 0) */
    public ScopedMap(){
    	nestingLevel = 0;
    	scopeMap = new HashMap<Integer, HashMap<K,V>>();
    	scopeMap.put(nestingLevel, new HashMap<K,V>());
    }

    /** sets the ScopedMap to a new scope nested inside the previous one;
        the nesting level increases by one */
    public void enterScope(){
    	nestingLevel++;
    	scopeMap.put(nestingLevel, new HashMap<K,V>());
    }

    /** exits from the current scope back to the containing one;
        the nesting level, which must have been positive, decreases by one */
    public void exitScope(){
    	if (nestingLevel > 0) {
    		scopeMap.remove(nestingLevel);
    		nestingLevel--;
    	}
    }

    /** puts the key/value pair in at the current scope;
        if the key is already in at the current nesting level,
        the new value replaces the old one;
        neither the key nor the value may be null */
    public void put(K key, V value) {
    	if (key != null || value != null)
    		scopeMap.get(nestingLevel).put(key, value);
    }

    /** gets the value corresponding to the key, at the innermost scope for which there is one;
        if there is none, returns null */
    public V get(K key) {
    	int idx = nestingLevel;
    	while (idx >= 0) {
    		if (scopeMap.get(idx).containsKey(key))
    			return scopeMap.get(idx).get(key);
    		idx--;
    	}
    	return null;
    }
    
    /** returns true if the key has a value at the current scope (ignoring surrounding ones) */
    public boolean isLocal(K key) {
    	if (scopeMap.get(nestingLevel).containsKey(key))
    		return true;
    	return false;
    }
    
    /** returns the current nesting level */
    public int getNestingLevel() {
    	return nestingLevel;
    }
}
