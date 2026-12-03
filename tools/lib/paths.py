"""Repository paths of the tools, in one place: no step counts parent folders of its own file."""
import pathlib

TOOLS = pathlib.Path(__file__).resolve().parents[1]
ROOT = TOOLS.parent
DOCS = ROOT / 'docs'
# The resource folder the tools write (src/main/resources holds the hand-written resources)
RESOURCES = ROOT / 'src' / 'main' / 'resources-tools'
# Data tables read by the mod (/foodindustrial/*.json)
TABLES = RESOURCES / 'foodindustrial'
ASSETS = RESOURCES / 'assets' / 'foodindustrial'
TEXTURES = ASSETS / 'textures'
# Reports for the designers (the data run writes its own to versions/<node>/build/reports/foodindustrial)
REPORTS = ROOT / 'build' / 'reports' / 'foodindustrial'


def node_dir(node):
    """versions/<node>: the node's data-run output and reports."""
    return ROOT / 'versions' / node
