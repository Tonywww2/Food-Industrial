"""PNG output that leaves a file alone when its pixels would not change.

The same image saved by two Pillow builds can differ in its compressed bytes (a Pillow with zlib-ng compresses
differently from one with zlib; the committed textures come from both), so rewriting an unchanged texture would only
churn its bytes. A texture is written only when the file is missing or decodes to other pixels (size, mode or RGBA
values); otherwise the file keeps its bytes (user, 2026-12-02).
"""
import io
import pathlib
import shutil

from PIL import Image


def same_pixels(path, image):
    """Whether the PNG at path holds image's size, mode and RGBA pixels."""
    path = pathlib.Path(path)
    if not path.is_file():
        return False
    with Image.open(path) as old:
        return (old.size == image.size and old.mode == image.mode
                and old.convert('RGBA').tobytes() == image.convert('RGBA').tobytes())


def save(image, path):
    """Saves image to path (PNG) unless the file already holds the same pixels; returns whether it wrote."""
    path = pathlib.Path(path)
    if same_pixels(path, image):
        return False
    image.save(path)
    return True


def write_bytes(data, path):
    """Writes encoded PNG bytes to path unless the file already holds the same pixels; returns whether it wrote."""
    path = pathlib.Path(path)
    with Image.open(io.BytesIO(data)) as image:
        image.load()
        if same_pixels(path, image):
            return False
    path.write_bytes(data)
    return True


def copy(source, target):
    """Copies the PNG source to target unless target already holds the same pixels; returns whether it copied."""
    with Image.open(source) as image:
        image.load()
        if same_pixels(target, image):
            return False
    shutil.copyfile(source, target)
    return True
