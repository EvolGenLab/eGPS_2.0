from itertools import islice


def sort_dict_by_value(d: dict[str, int], top_n: int | None = None) -> list[tuple[str, int]]:
    """Sort a dictionary by value in descending order and optionally return the top N entries.

    Parameters:
        d: Dictionary mapping string keys to integer values.
        top_n: If provided, only the top N entries are returned.

    Returns:
        A list of (key, value) tuples sorted by value descending.
    """
    return sorted(d.items(), key=lambda x: x[1], reverse=True)[:top_n]


def head(iterable, n: int):
    """Return the first *n* items from *iterable* as an iterator.

    Parameters:
        iterable: Any iterable.
        n: Number of items to take.

    Returns:
        An iterator over the first *n* items.
    """
    return islice(iterable, n)
